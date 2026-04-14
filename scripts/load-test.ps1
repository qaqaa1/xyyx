# 本地压测（PowerShell 5.1+）：并发 Job，统计耗时、成功/失败与 HTTP 状态码
# 用法: .\scripts\load-test.ps1 [-BaseUrl http://127.0.0.1:8080] [-Total 500] [-Workers 20]
param(
    [string] $BaseUrl = "http://127.0.0.1:8080",
    [int] $Total = 400,
    [int] $Workers = 20
)

$ErrorActionPreference = "Continue"

function Invoke-Batch {
    param([string]$Path, [int]$Count, [int]$ThreadCount)
    $uri = "$BaseUrl$Path"
    $per = [math]::Max(1, [math]::Ceiling($Count / $ThreadCount))

    $sb = {
        param($U, $N)
        $codes = @{}
        $fail = 0
        for ($i = 0; $i -lt $N; $i++) {
            try {
                $r = Invoke-WebRequest -Uri $U -UseBasicParsing -TimeoutSec 120
                $c = [string]$r.StatusCode
                if ($null -eq $codes[$c]) { $codes[$c] = 0 }
                $codes[$c]++
            }
            catch {
                $fail++
                $ex = $_.Exception.Response
                if ($null -ne $ex -and $null -ne $ex.StatusCode) {
                    $c = [int]$ex.StatusCode.value__
                    $k = [string]$c
                    if ($null -eq $codes[$k]) { $codes[$k] = 0 }
                    $codes[$k]++
                } else {
                    if ($null -eq $codes["err"]) { $codes["err"] = 0 }
                    $codes["err"]++
                }
            }
        }
        [PSCustomObject]@{ codes = $codes; fail = $fail; n = $N }
    }

    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    $jobs = 1..$ThreadCount | ForEach-Object {
        Start-Job -ScriptBlock $sb -ArgumentList $uri, $per
    }
    $raw = $jobs | Wait-Job | Receive-Job
    $sw.Stop()

    $merged = @{}
    $totalFail = 0
    $totalReq = 0
    foreach ($o in $raw) {
        $totalFail += $o.fail
        $totalReq += $o.n
        foreach ($k in $o.codes.Keys) {
            if ($null -eq $merged[$k]) { $merged[$k] = 0 }
            $merged[$k] += $o.codes[$k]
        }
    }

    [PSCustomObject]@{
        Path         = $Path
        Uri          = $uri
        ElapsedMs    = [int]$sw.ElapsedMilliseconds
        TotalPlanned = ($ThreadCount * $per)
        TotalDone    = $totalReq
        Fail         = $totalFail
        Rps          = [math]::Round($totalReq / [math]::Max($sw.Elapsed.TotalSeconds, 0.001), 2)
        StatusCodes  = $merged
    }
}

Write-Host "=== load test BaseUrl=$BaseUrl Total~$Total Workers=$Workers ===" -ForegroundColor Cyan

Write-Host ""
Write-Host "[1] GET /actuator/health (no rate limit on this path)" -ForegroundColor Yellow
$h = Invoke-Batch -Path "/actuator/health" -Count $Total -ThreadCount $Workers
Write-Host "  elapsed_ms: $($h.ElapsedMs)  requests: $($h.TotalDone)  rps: $($h.Rps)"
Write-Host "  status: $($h.StatusCodes | ConvertTo-Json -Compress)"

Write-Host ""
Write-Host "[2] GET /api/coupons/templates (SlidingWindowRateLimit e.g. 120/min per IP; expect 429 under burst)" -ForegroundColor Yellow
$c = Invoke-Batch -Path "/api/coupons/templates" -Count $Total -ThreadCount $Workers
Write-Host "  elapsed_ms: $($c.ElapsedMs)  requests: $($c.TotalDone)  rps: $($c.Rps)"
Write-Host "  status: $($c.StatusCodes | ConvertTo-Json -Compress)"

Write-Host ""
Write-Host "Done." -ForegroundColor Green

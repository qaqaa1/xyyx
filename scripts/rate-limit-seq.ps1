$uri = "http://127.0.0.1:8080/api/coupons/templates"
$ok200 = 0
$ok429 = 0
$other = 0
1..150 | ForEach-Object {
    try {
        $r = Invoke-WebRequest -Uri $uri -UseBasicParsing -TimeoutSec 30
        if ($r.StatusCode -eq 200) { $ok200++ }
    }
    catch {
        $ex = $_.Exception.Response
        if ($null -ne $ex -and $null -ne $ex.StatusCode) {
            $c = [int]$ex.StatusCode.value__
            if ($c -eq 429) { $ok429++ } else { $other++ }
        }
        else { $other++ }
    }
}
Write-Host "sequential 150: 200=$ok200 429=$ok429 other=$other"

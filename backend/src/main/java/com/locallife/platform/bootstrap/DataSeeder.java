package com.locallife.platform.bootstrap;

import com.locallife.platform.store.Store;
import com.locallife.platform.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@Order(1)
@Slf4j
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private static final String DEMO_MERCHANT_EMAIL = "merchant@demo.com";

    /**
     * PgVectorStore 要求文档主键为合法 UUID，不能使用任意字符串。
     * 用确定性 UUID（由固定 key 派生），便于 delete 幂等与排查。
     */
    private static String uuidForSeedDoc(int storeIndex1Based, int docIndex0to3) {
        String key = String.format("xyyx-seed-s%02d-%c", storeIndex1Based, 'a' + docIndex0to3);
        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)).toString();
    }

    /**
     * 每家店 4 条知识：营业/配送/特色/售后，便于 RAG 检索。
     */
    private static final String[][] KNOWLEDGE = new String[][]{
            {
                    "【示例鲜果店】营业时间：每日 09:00-22:00，节假日照常。门店支持到店自提与同城配送。",
                    "【示例鲜果店】配送：门店周边约 5 公里内可配送，起送 20 元；恶劣天气可能延迟，请以订单页为准。",
                    "【示例鲜果店】特色：当季鲜果、果切拼盘与酸奶捞；支持企业团购与发票（请提前联系店长）。",
                    "【示例鲜果店】售后：签收后 24 小时内如遇质量问题可拍照联系客服协商处理。"
            },
            {
                    "【老城烧烤铺】营业时间：午市 11:30-14:00，晚市 17:00-次日 02:00，适合夜宵。",
                    "【老城烧烤铺】配送：夜间配送范围以订单页为准；炭烤类建议到店口感更佳。",
                    "【老城烧烤铺】特色：羊肉串、牛肉串、烤茄子与凉菜；辣度可在下单时备注。",
                    "【老城烧烤铺】售后：餐品撒漏或错送请当场拍照联系商家，我们会尽快补送或退款。"
            },
            {
                    "【鲜味火锅城】营业时间：每日 10:30-23:00，包间建议提前电话预订。",
                    "【鲜味火锅城】配送：目前以堂食为主，部分锅底与套餐支持外带，详见门店公告。",
                    "【鲜味火锅城】特色：鸳鸯锅、鲜切牛羊肉与手工虾滑；蘸料台自助。",
                    "【鲜味火锅城】售后：团购与优惠券使用规则以券面说明为准，节假日可能限制使用。"
            },
            {
                    "【轻食沙拉坊】营业时间：工作日 10:00-20:30，周末 10:00-19:00。",
                    "【轻食沙拉坊】配送：写字楼周边午餐高峰可能延长配送时间，请尽早下单。",
                    "【轻食沙拉坊】特色：低脂沙拉、鸡胸肉全麦卷与能量碗；可备注少酱/去酱。",
                    "【轻食沙拉坊】售后：生鲜类不支持无理由退换，错送漏送请联系客服处理。"
            },
            {
                    "【便民超市站】营业时间：每日 08:00-22:00，支持到店自提与短距配送。",
                    "【便民超市站】配送：重物与整箱水可能收取额外搬运费，以结算页为准。",
                    "【便民超市站】特色：饮料零食、日用百货与简单冷链；不定期满减活动。",
                    "【便民超市站】售后：非质量问题日用品一经售出原则上不退换；商品破损请拒收并联系客服。"
            }
    };

    private final UserRepository userRepository;
    private final MysqlBusinessSeeder mysqlBusinessSeeder;
    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    @Value("${app.demo.seed-vector:true}")
    private boolean seedVector;

    @Value("${spring.ai.vectorstore.pgvector.schema-name:public}")
    private String pgVectorSchema;

    @Value("${spring.ai.vectorstore.pgvector.table-name:xyyx}")
    private String pgVectorTable;

    @Override
    public void run(ApplicationArguments args) {
        boolean firstInstall = !userRepository.findByEmail(DEMO_MERCHANT_EMAIL).isPresent();
        log.info("补全演示数据（MySQL 幂等，5 个商家）；首次安装: {}", firstInstall);

        List<Store> stores = mysqlBusinessSeeder.seedDemoData();
        if (stores.size() != KNOWLEDGE.length) {
            log.warn("演示店铺数量 {} 与知识片段配置 {} 不一致，向量种子可能不完整", stores.size(), KNOWLEDGE.length);
        }

        if (!seedVector) {
            log.info("已跳过向量库种子（app.demo.seed-vector=false），PgVector 不会写入演示文档");
            return;
        }

        seedKnowledge(stores);
    }

    private void seedKnowledge(List<Store> stores) {
        int n = Math.min(stores.size(), KNOWLEDGE.length);
        List<Document> docs = new ArrayList<>();
        List<String> seedIds = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Store st = stores.get(i);
            int idx = i + 1;
            for (int j = 0; j < KNOWLEDGE[i].length; j++) {
                String id = uuidForSeedDoc(idx, j);
                seedIds.add(id);
                var meta = Map.<String, Object>of(
                        "storeId", st.getId(),
                        "storeName", st.getName()
                );
                docs.add(new Document(id, KNOWLEDGE[i][j], meta));
            }
        }

        try {
            // 不用 VectorStore.delete：其实现会对 id 调用 UUID.fromString，旧构建/异常数据易失败；改为直连 PG 删除
            deleteSeedRowsInPg(seedIds);
            vectorStore.add(docs);
            log.info("RAG 演示文档已写入 PgVector（{} 条，覆盖 {} 个商家）", docs.size(), n);
        } catch (Exception e) {
            log.warn(
                    "向量库种子失败（常见原因：Embedding API 额度/密钥/网络，或 PG 不可达）。MySQL 演示数据已就绪。",
                    e
            );
        }
    }

    private void deleteSeedRowsInPg(List<String> uuidStrings) {
        if (uuidStrings.isEmpty()) {
            return;
        }
        String fq = pgVectorSchema + "." + pgVectorTable;
        for (String id : uuidStrings) {
            jdbcTemplate.update("DELETE FROM " + fq + " WHERE id = CAST(? AS uuid)", id);
        }
    }
}

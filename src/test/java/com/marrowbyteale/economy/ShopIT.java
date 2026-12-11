package com.marrowbyteale.economy;

import static com.marrowbyteale.support.TestApi.bearer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.marrowbyteale.account.UserRepository;
import com.marrowbyteale.support.TestApi;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Shop, purchases, inventory and admin shop offers against MySQL, including the profile lock under concurrency. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ShopIT {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private ResultActions buy(String token, long offerId, int quantity) throws Exception {
        return mvc.perform(post("/api/me/purchases").header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"offerId\":%d,\"quantity\":%d}".formatted(offerId, quantity)));
    }

    private long offerId(String token, String name) throws Exception {
        String body = mvc.perform(get("/api/shop/offers").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Number> ids = JsonPath.read(body, "$[?(@.name == '%s')].id".formatted(name));
        return ids.getFirst().longValue();
    }

    private long createOffer(String admin, String json) throws Exception {
        String body = mvc.perform(post("/api/admin/shop-offers").header(HttpHeaders.AUTHORIZATION, bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, startsWith("/api/admin/shop-offers/")))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    @Test
    void buyingCoffeeBeansDebitsStoryPointsAndCreditsBeans() throws Exception {
        String player = TestApi.registerPlayer(mvc, TestApi.uniqueName("bean"));
        long coffee = offerId(player, "Coffee Bean");

        String body = buy(player, coffee, 5)
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, startsWith("/api/me/purchases/")))
                .andExpect(jsonPath("$.totalPrice").value(25))
                .andExpect(jsonPath("$.wallet.storyPoints").value(75))
                .andExpect(jsonPath("$.wallet.coffeeBeans").value(5))
                .andReturn().getResponse().getContentAsString();
        long purchaseId = ((Number) JsonPath.read(body, "$.id")).longValue();

        mvc.perform(get("/api/me/purchases/" + purchaseId).header(HttpHeaders.AUTHORIZATION, bearer(player)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Coffee Bean"));
        mvc.perform(get("/api/me/purchases").header(HttpHeaders.AUTHORIZATION, bearer(player)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].id").value(purchaseId));

        String stranger = TestApi.registerPlayer(mvc, TestApi.uniqueName("strg"));
        mvc.perform(get("/api/me/purchases/" + purchaseId).header(HttpHeaders.AUTHORIZATION, bearer(stranger)))
                .andExpect(status().isNotFound());
    }

    @Test
    void tooExpensiveIs409AndChangesNothing() throws Exception {
        String player = TestApi.registerPlayer(mvc, TestApi.uniqueName("poor"));
        long duck = offerId(player, "Rubber Duck");

        buy(player, duck, 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_STORY_POINTS"));
        mvc.perform(get("/api/me/inventory").header(HttpHeaders.AUTHORIZATION, bearer(player)))
                .andExpect(jsonPath("$.wallet.storyPoints").value(100))
                .andExpect(jsonPath("$.wallet.rubberDucks").value(0));
    }

    @Test
    void parallelPurchasesNeverSpendTheSameStoryPointsTwice() throws Exception {
        String player = TestApi.registerPlayer(mvc, TestApi.uniqueName("race"));
        long lucky = offerId(player, "Lucky Commit");
        CountDownLatch start = new CountDownLatch(1);
        Callable<Integer> attempt = () -> {
            start.await();
            return buy(player, lucky, 1).andReturn().getResponse().getStatus();
        };

        List<Integer> statuses;
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            List<Future<Integer>> futures = List.of(pool.submit(attempt), pool.submit(attempt));
            start.countDown();
            statuses = List.of(futures.get(0).get(), futures.get(1).get());
        }

        assertThat(statuses).containsExactlyInAnyOrder(201, 409);
        mvc.perform(get("/api/me/inventory").header(HttpHeaders.AUTHORIZATION, bearer(player)))
                .andExpect(jsonPath("$.wallet.storyPoints").value(40))
                .andExpect(jsonPath("$.wallet.luckyCommits").value(1));
    }

    @Test
    void aBoughtDeskItemAppearsInTheInventory() throws Exception {
        String admin = TestApi.adminToken(mvc, users, passwordEncoder);
        String adminOffers = mvc.perform(get("/api/admin/shop-offers").header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Number> fernIds = JsonPath.read(adminOffers, "$[?(@.name == 'Office Fern')].deskItemId");
        long cheapFern = createOffer(admin, """
                {"kind":"DESK_ITEM","deskItemId":%d,"quantity":1,"price":10,"position":900}"""
                .formatted(fernIds.getFirst().longValue()));
        String player = TestApi.registerPlayer(mvc, TestApi.uniqueName("fern"));

        buy(player, cheapFern, 2).andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors[0].field").value("quantity"));
        buy(player, cheapFern, 1)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.items[0].name").value("Office Fern"))
                .andExpect(jsonPath("$.items[0].level").value(0));
        mvc.perform(get("/api/me/inventory").header(HttpHeaders.AUTHORIZATION, bearer(player)))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].name").value("Starter Keyboard"))
                .andExpect(jsonPath("$.items[0].equipped").value(true))
                .andExpect(jsonPath("$.items[1].name").value("Office Fern"))
                .andExpect(jsonPath("$.items[1].glowTier").value("NONE"))
                .andExpect(jsonPath("$.wallet.storyPoints").value(90));

        // Bought once, so delete only deactivates it; the purchase history keeps its offer.
        mvc.perform(delete("/api/admin/shop-offers/" + cheapFern).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/admin/shop-offers/" + cheapFern).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
        buy(player, cheapFern, 1).andExpect(status().isNotFound());
    }

    @Test
    void adminShopOfferCrud() throws Exception {
        String admin = TestApi.adminToken(mvc, users, passwordEncoder);
        long id = createOffer(admin, """
                {"kind":"MATERIAL","material":"COFFEE_BEAN","quantity":10,"price":45,"position":901}""");

        mvc.perform(patch("/api/admin/shop-offers/" + id).header(HttpHeaders.AUTHORIZATION, bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"active\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
        mvc.perform(post("/api/admin/shop-offers").header(HttpHeaders.AUTHORIZATION, bearer(admin))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kind\":\"MATERIAL\",\"quantity\":1,\"price\":0,\"position\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("price"));
        mvc.perform(delete("/api/admin/shop-offers/" + id).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/admin/shop-offers/" + id).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNotFound());

        String player = TestApi.registerPlayer(mvc, TestApi.uniqueName("noad"));
        mvc.perform(get("/api/admin/shop-offers").header(HttpHeaders.AUTHORIZATION, bearer(player)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/shop/offers").header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isForbidden());
    }
}

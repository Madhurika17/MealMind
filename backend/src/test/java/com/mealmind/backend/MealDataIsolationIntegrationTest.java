package com.mealmind.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * End-to-end check (real security, services and H2 database) that one user can never
 * read, change or delete another user's meals or see them in daily nutrition totals.
 */
@SpringBootTest
@AutoConfigureMockMvc
class MealDataIsolationIntegrationTest {

    // Food id 1 is "Roti" from V2: 120 kcal per piece.
    private static final String DATE = LocalDate.of(2026, 12, 10).toString();

    @Autowired
    private MockMvc mockMvc;

    @Test
    void usersCannotAccessEachOthersMeals() throws Exception {
        String ownerToken = registerAndLogin();
        String otherToken = registerAndLogin();

        String created = mockMvc.perform(post("/api/v1/meals")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mealJson("DINNER", 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalCalories").value(240.0))
                // Roti has 2 g fibre per piece (V6), stored as a snapshot on the item.
                .andExpect(jsonPath("$.items[0].fibre").value(4.0))
                .andReturn().getResponse().getContentAsString();
        Integer mealId = JsonPath.read(created, "$.id");

        // Owner sees the meal and its totals.
        mockMvc.perform(get("/api/v1/meals/" + mealId).header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/nutrition/daily").queryParam("date", DATE)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(jsonPath("$.totalCalories").value(240.0))
                .andExpect(jsonPath("$.fibre").value(4.0));

        // The other user sees nothing and cannot touch it.
        mockMvc.perform(get("/api/v1/meals").header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/v1/meals/" + mealId).header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/v1/meals/" + mealId)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mealJson("DINNER", 1)))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/meals/" + mealId + "/items")
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"foodId\":1,\"quantity\":1,\"unit\":\"piece\"}]}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/v1/meals/" + mealId).header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/v1/nutrition/daily").queryParam("date", DATE)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(jsonPath("$.totalCalories").value(0.0));

        // Owner's meal is unchanged after the other user's attempts.
        mockMvc.perform(get("/api/v1/meals/" + mealId).header("Authorization", "Bearer " + ownerToken))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.totalCalories").value(240.0));
    }

    @Test
    void secondMealOfSameTypeAndDayIsMergedAndOversizedQuantityRejected() throws Exception {
        String token = registerAndLogin();

        String first = mockMvc.perform(post("/api/v1/meals")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mealJson("LUNCH", 1)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer mealId = JsonPath.read(first, "$.id");

        mockMvc.perform(post("/api/v1/meals")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mealJson("LUNCH", 2)))
                .andExpect(jsonPath("$.id").value(mealId))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.totalCalories").value(360.0));

        mockMvc.perform(get("/api/v1/meals").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(post("/api/v1/meals")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mealJson("SNACK", 9999)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Quantity must not exceed 5000."));
    }

    private String registerAndLogin() throws Exception {
        String username = "user-" + UUID.randomUUID() + "@example.com";
        String credentials = "{\"username\":\"" + username + "\",\"password\":\"password123\"}";

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"password123\",\"name\":\"Test\"}"))
                .andExpect(status().isCreated());

        String login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credentials))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(login, "$.accessToken");
    }

    private String mealJson(String mealType, double rotiPieces) {
        return """
                {"mealType":"%s","mealDate":"%s","inputType":"MANUAL",
                 "items":[{"foodId":1,"quantity":%s,"unit":"piece"}]}
                """.formatted(mealType, DATE, rotiPieces);
    }
}

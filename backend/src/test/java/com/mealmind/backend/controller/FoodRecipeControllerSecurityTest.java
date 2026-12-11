package com.mealmind.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mealmind.backend.config.SecurityConfig;
import com.mealmind.backend.dto.food.FoodResponse;
import com.mealmind.backend.entity.Role;
import com.mealmind.backend.dto.recipe.RecipeResponse;
import com.mealmind.backend.exception.GlobalExceptionHandler;
import com.mealmind.backend.security.JwtAuthenticationFilter;
import com.mealmind.backend.security.JwtService;
import com.mealmind.backend.service.FoodService;
import com.mealmind.backend.service.RecipeService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest({FoodController.class, RecipeController.class})
@Import({SecurityConfig.class, GlobalExceptionHandler.class, JwtAuthenticationFilter.class, JwtService.class})
class FoodRecipeControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private FoodService foodService;

    @MockitoBean
    private RecipeService recipeService;

    @Test
    void foodEndpointsRequireJwtAndAllowAuthenticatedRequests() throws Exception {
        mockMvc.perform(get("/api/v1/foods"))
                .andExpect(status().isUnauthorized());

        when(foodService.getFoods()).thenReturn(List.of(foodResponse()));
        mockMvc.perform(get("/api/v1/foods")
                        .header("Authorization", "Bearer " + jwtService.generateToken(1L)))
                .andExpect(status().isOk());
    }

    @Test
    void foodSearchIsAvailableToAuthenticatedUsers() throws Exception {
        when(foodService.searchFoods("paneer")).thenReturn(List.of(foodResponse()));

        mockMvc.perform(get("/api/v1/foods/search").queryParam("query", "paneer")
                        .header("Authorization", "Bearer " + jwtService.generateToken(1L)))
                .andExpect(status().isOk());
    }

    @Test
    void onlyAdminsCanChangeTheFoodAndRecipeKnowledgeBase() throws Exception {
        when(foodService.createFood(any())).thenReturn(foodResponse());
        var userToken = jwtService.generateToken(1L, Role.USER);
        var adminToken = jwtService.generateToken(2L, Role.ADMIN);

        mockMvc.perform(post("/api/v1/foods")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(foodRequestJson()))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/foods/1").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/recipes/1").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/foods")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(foodRequestJson()))
                .andExpect(status().isCreated());
    }

    @Test
    void recipeEndpointsRequireJwtAndAllowAuthenticatedRequests() throws Exception {
        mockMvc.perform(get("/api/v1/recipes"))
                .andExpect(status().isUnauthorized());

        when(recipeService.getRecipes()).thenReturn(List.<RecipeResponse>of());
        mockMvc.perform(get("/api/v1/recipes")
                        .header("Authorization", "Bearer " + jwtService.generateToken(1L)))
                .andExpect(status().isOk());
    }

    @Test
    void corsAllowsOnlyConfiguredOrigins() throws Exception {
        mockMvc.perform(options("/api/v1/foods")
                        .header("Origin", "https://app.mealmind.test")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://app.mealmind.test"));

        mockMvc.perform(options("/api/v1/foods")
                        .header("Origin", "https://evil.example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    private FoodResponse foodResponse() {
        return new FoodResponse(
        1L, "Paneer", "Dairy", "g", 100.0, 265.0,
        18.0, 1.0, 20.0, "Test data", null);
    }

    private String foodRequestJson() {
        return """
                {"name":"Paneer","category":"Dairy","servingUnit":"g","servingQuantity":100,
                 "calories":265,"protein":18,"carbohydrates":1,"fat":20,"source":"Test data"}
                """;
    }
}

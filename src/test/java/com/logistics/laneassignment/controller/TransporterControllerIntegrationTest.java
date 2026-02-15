package com.logistics.laneassignment.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransporterControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldSaveInputDataSuccessfully() throws Exception {
        String requestBody = """
                {
                  "lanes": [
                    {"id": 1, "origin": "Mumbai", "destination": "Delhi"},
                    {"id": 2, "origin": "Delhi", "destination": "Bangalore"}
                  ],
                  "transporters": [
                    {
                      "id": 10,
                      "name": "Arrow Logistics",
                      "laneQuotes": [
                        {"laneId": 1, "quote": 5000},
                        {"laneId": 2, "quote": 6200}
                      ]
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/transporters/input")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Input data saved successfully."));
    }

    @Test
    void shouldReturnBadRequestWhenRequestIsInvalid() throws Exception {
        String requestBody = """
                {
                  "lanes": [],
                  "transporters": []
                }
                """;

        mockMvc.perform(post("/api/v1/transporters/input")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("Request validation failed"));
    }

    @Test
    void shouldGenerateOptimizedAssignments() throws Exception {
        String inputBody = """
                {
                  "lanes": [
                    {"id": 1, "origin": "Mumbai", "destination": "Delhi"},
                    {"id": 2, "origin": "Delhi", "destination": "Bangalore"},
                    {"id": 3, "origin": "Pune", "destination": "Hyderabad"}
                  ],
                  "transporters": [
                    {
                      "id": 1,
                      "name": "North Star Freight",
                      "laneQuotes": [
                        {"laneId": 1, "quote": 5},
                        {"laneId": 2, "quote": 5}
                      ]
                    },
                    {
                      "id": 2,
                      "name": "Coastal Roadlines",
                      "laneQuotes": [
                        {"laneId": 2, "quote": 2},
                        {"laneId": 3, "quote": 2}
                      ]
                    },
                    {
                      "id": 3,
                      "name": "Express Haul",
                      "laneQuotes": [
                        {"laneId": 1, "quote": 3},
                        {"laneId": 3, "quote": 9}
                      ]
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/transporters/input")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inputBody))
                .andExpect(status().isOk());

        String assignmentBody = """
                {
                  "maxTransporters": 2
                }
                """;

        mockMvc.perform(post("/api/v1/transporters/assignment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assignmentBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.totalCost").value(7))
                .andExpect(jsonPath("$.selectedTransporters[0]").value(2))
                .andExpect(jsonPath("$.selectedTransporters[1]").value(3))
                .andExpect(jsonPath("$.assignments[0].laneId").value(1))
                .andExpect(jsonPath("$.assignments[0].transporterId").value(3))
                .andExpect(jsonPath("$.assignments[1].laneId").value(2))
                .andExpect(jsonPath("$.assignments[1].transporterId").value(2))
                .andExpect(jsonPath("$.assignments[2].laneId").value(3))
                .andExpect(jsonPath("$.assignments[2].transporterId").value(2));
    }

    @Test
    void shouldReturnBadRequestWhenMaxTransportersCannotCoverAllLanes() throws Exception {
        String inputBody = """
                {
                  "lanes": [
                    {"id": 101, "origin": "City A", "destination": "City B"},
                    {"id": 102, "origin": "City C", "destination": "City D"}
                  ],
                  "transporters": [
                    {
                      "id": 21,
                      "name": "Single Lane Carrier 1",
                      "laneQuotes": [
                        {"laneId": 101, "quote": 1000}
                      ]
                    },
                    {
                      "id": 22,
                      "name": "Single Lane Carrier 2",
                      "laneQuotes": [
                        {"laneId": 102, "quote": 1000}
                      ]
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/transporters/input")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(inputBody))
                .andExpect(status().isOk());

        String assignmentBody = """
                {
                  "maxTransporters": 1
                }
                """;

        mockMvc.perform(post("/api/v1/transporters/assignment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assignmentBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("No feasible assignment found for maxTransporters=1"));
    }

    @Test
    void shouldReplaceOldDatasetWhenNewInputIsSubmitted() throws Exception {
        String firstInputBody = """
                {
                  "lanes": [
                    {"id": 1, "origin": "A", "destination": "B"}
                  ],
                  "transporters": [
                    {
                      "id": 1,
                      "name": "Carrier One",
                      "laneQuotes": [
                        {"laneId": 1, "quote": 100}
                      ]
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/transporters/input")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstInputBody))
                .andExpect(status().isOk());

        String secondInputBody = """
                {
                  "lanes": [
                    {"id": 2, "origin": "C", "destination": "D"}
                  ],
                  "transporters": [
                    {
                      "id": 2,
                      "name": "Carrier Two",
                      "laneQuotes": [
                        {"laneId": 2, "quote": 200}
                      ]
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/transporters/input")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(secondInputBody))
                .andExpect(status().isOk());

        String assignmentBody = """
                {
                  "maxTransporters": 1
                }
                """;

        mockMvc.perform(post("/api/v1/transporters/assignment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(assignmentBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.totalCost").value(200))
                .andExpect(jsonPath("$.assignments.length()").value(1))
                .andExpect(jsonPath("$.assignments[0].laneId").value(2))
                .andExpect(jsonPath("$.assignments[0].transporterId").value(2));
    }
}

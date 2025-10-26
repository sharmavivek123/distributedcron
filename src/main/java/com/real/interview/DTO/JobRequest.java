package com.real.interview.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobRequest {
    private String schedule; // CRON expression
    private String api; // API endpoint URL
    private String type; // ATLEAST_ONCE, ATMOST_ONCE, EXACTLY_ONCE
    private String httpMethod; // GET, POST, PUT, DELETE
    private String requestBody; // JSON request body (optional)
}

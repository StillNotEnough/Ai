package com.personal.project.aiassistant.dto.responses;

import com.personal.project.aiassistant.dto.requests.UserDTO;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private List<UserDTO> users;
}
package backend.auth.DTOs;

import backend.auth.domain.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private Long id;
    private String email;
    private String username;

    public void fromUser(User user){
        this.id = user.getId();
        this.email = user.getEmail();
        this.username = user.getUsername();

    }

}

package ra.project.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JWTResponse {
    private Integer id;
    private String username;
    private String email;
    private String phone;
    private String fullname;
    private String avatar;
    private Collection<? extends GrantedAuthority> authorities;
    private String token;
}
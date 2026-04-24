package ru.diplom.chat_api.component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import ru.diplom.chat_api.utils.SecurityProperties;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthChannelInterceptor implements ChannelInterceptor {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel){
        StompHeaderAccessor headerAccessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if(headerAccessor != null && StompCommand.CONNECT.equals(headerAccessor.getCommand())){
            List<String> authorizations = headerAccessor.getNativeHeader(SecurityProperties.AUTHORIZATION);
            String token = null;

            if(authorizations !=null && !authorizations.isEmpty()){
                String bearerToken = authorizations.getFirst();
                if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(SecurityProperties.TOKEN_TYPE)){
                    token = bearerToken.substring(SecurityProperties.TOKEN_TYPE_LENGTH);
                }
            }
            if(token != null && jwtTokenProvider.validateToken(token)){
                String email = jwtTokenProvider.getEmailFromToken(token);
                if(email != null){
                    Authentication auth = new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority(SecurityProperties.ROLE_USER))
                    );

                    log.info("User {} authenticated via WebSocket", email);
                    headerAccessor.setUser(auth);
                }
            }else {
                log.warn("Invalid token");
            }
        }
        return message;
    }
}

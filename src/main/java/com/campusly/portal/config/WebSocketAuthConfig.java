package com.campusly.portal.config;

import com.campusly.portal.auth.JwtService;
import com.campusly.portal.repo.UserRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import java.util.List;

@Configuration
public class WebSocketAuthConfig implements WebSocketMessageBrokerConfigurer {
 private final JwtService jwt; private final UserRepository users;
 public WebSocketAuthConfig(JwtService jwt,UserRepository users){this.jwt=jwt;this.users=users;}
 @Override public void configureClientInboundChannel(ChannelRegistration registration){registration.interceptors(new ChannelInterceptor(){
  @Override public Message<?> preSend(Message<?> message,MessageChannel channel){StompHeaderAccessor accessor=StompHeaderAccessor.wrap(message);if(StompCommand.CONNECT.equals(accessor.getCommand())){String header=accessor.getFirstNativeHeader("Authorization");if(header==null||!header.startsWith("Bearer "))throw new AccessDeniedException("Bearer token required");try{String email=jwt.subject(header.substring(7));var user=users.findByEmailIgnoreCase(email).orElseThrow();accessor.setUser(new UsernamePasswordAuthenticationToken(email,null,List.of(new SimpleGrantedAuthority("ROLE_"+user.getRole().name()))));}catch(Exception e){throw new AccessDeniedException("Invalid WebSocket token");}}return message;}
 });}
}

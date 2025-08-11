package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;
import org.springframework.security.web.server.csrf.CsrfToken;
import org.springframework.security.web.server.csrf.ServerCsrfTokenRequestAttributeHandler;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@SpringBootApplication
public class DemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}

    @Bean
	public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
		http.csrf(csrf -> {
			csrf.csrfTokenRepository(CookieServerCsrfTokenRepository.withHttpOnlyFalse());
            csrf.csrfTokenRequestHandler(new ServerCsrfTokenRequestAttributeHandler());
            // Using the following handle fixes the problem (but only accepts CSRF tokens as headers)
            /*
			csrf.csrfTokenRequestHandler(new ServerCsrfTokenRequestAttributeHandler() {
				@Override
				public Mono<String> resolveCsrfTokenValue(ServerWebExchange exchange, CsrfToken csrfToken) {
					return Mono.defer(() -> {
						String token = exchange.getRequest().getHeaders().getFirst(csrfToken.getHeaderName());
						if (token != null) {
							return Mono.just(token);
						}
						return Mono.empty();
					});
				}
			});
            */
		});
		
		return http.build();
	}
}

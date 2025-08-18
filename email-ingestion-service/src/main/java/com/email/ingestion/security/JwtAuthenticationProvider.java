// package com.email.ingestion.security;

// import io.micronaut.core.annotation.Nullable;
// import io.micronaut.http.HttpRequest;
// import io.micronaut.security.authentication.provider.AuthenticationProvider;
// import io.micronaut.security.authentication.AuthenticationRequest;
// import io.micronaut.security.authentication.AuthenticationResponse;
// import jakarta.inject.Singleton;
// import org.reactivestreams.Publisher;
// import reactor.core.publisher.Flux;
// import reactor.core.publisher.FluxSink;

// import java.util.Map;

// @Singleton
// public class JwtAuthenticationProvider implements AuthenticationProvider<HttpRequest<?>> {
    
//     @Override
//     public Publisher<AuthenticationResponse> authenticate(
//             @Nullable HttpRequest<?> httpRequest,
//             AuthenticationRequest<?, ?> authenticationRequest) {
        
//         return Flux.create(emitter -> {
//             String username = authenticationRequest.getIdentity().toString();
//             String password = authenticationRequest.getSecret().toString();
            
//             if (isValidUser(username, password)) {
//                 emitter.next(AuthenticationResponse.success(username, Map.of(
//                     "roles", "USER",
//                     "service", "email-ingestion"
//                 )));
//             } else {
//                 emitter.next(AuthenticationResponse.failure("Invalid credentials"));
//             }
//             emitter.complete();
//         }, FluxSink.OverflowStrategy.ERROR);
//     }
    
//     private boolean isValidUser(String username, String password) {
//         // In production, this would validate against a user store
//         return "emailuser".equals(username) && "password123".equals(password);
//     }
// }



/// THIS WAS implemnted for learning dose not realy need to use this because, we will be using Micronaut built in JWT 
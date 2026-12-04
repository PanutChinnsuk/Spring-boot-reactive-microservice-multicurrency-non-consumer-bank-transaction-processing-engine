package com.panut.centralbanking.securitygateway.infrastructure.security.filter;

import com.panut.centralbanking.securitygateway.infrastructure.modelread.AccessSession;
import com.panut.centralbanking.securitygateway.infrastructure.security.access.AccessService;
import com.panut.centralbanking.securitygateway.infrastructure.security.ratelimiting.RateLimitingService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@NoArgsConstructor
@AllArgsConstructor
@Getter
class Forwarded {
    private String hostIp;
    private String routingPath;
    private AccessSession possibleCurrentSession;


    public boolean noAccessRouting() {
        return false;
    }

    public boolean hasSession() {
        return this.possibleCurrentSession != null;
    }

    public Forwarded possibleCurrentSession(final AccessSession accessSession) {
        this.possibleCurrentSession = accessSession;

        return this;
    }
};

public class RoutingFilter implements GlobalFilter, Ordered {
    private final AccessService accessService;
    private final RateLimitingService rateLimitingService;

    public RoutingFilter(AccessService accessService,
                         RateLimitingService rateLimitingService) {
        this.accessService = accessService;
        this.rateLimitingService = rateLimitingService;
    }


    public boolean accessCheck() {
        return true;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return Mono.defer(() -> {
            var request = exchange.getRequest();
            var path = request.getPath().contextPath()
                    .value();
            var xffIp = request.getHeaders()
                    .getFirst("X-Forwarded-For");

            var ip = xffIp != null && !xffIp.isEmpty()
                    ? xffIp
                    : request.getRemoteAddress()
                    .getAddress()
                    .getHostAddress();

            return Mono.just(new Forwarded(ip, path, null));
        }).flatMap(forwarded -> {
            if (forwarded.noAccessRouting())
                return Mono.just(forwarded);

            return accessService.validate()
                    .map(forwarded::possibleCurrentSession);
        }).flatMap(forwarded -> {
            if (!forwarded.hasSession())
                return rateLimitingService.rateLimit(
                        forwarded.getHostIp());

            return rateLimitingService.rateLimit(
                    forwarded.getPossibleCurrentSession().getUserId()
            );
        })
       .then(chain.filter(exchange));
    }

    @Override
    public int getOrder() {
        return -500;
    }
}

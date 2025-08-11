Minimal example which exposed an issue with enabling CSRF handling in Spring Security
in a Spring Gloud Gateway Webflux server.

When CSRF handling is enabled it will eventually lead to cloud gateway sending
corrupt HTTP requests to a downstream server:

```
172.17.0.1 - - [11/Aug/2025:12:26:20 +0000] "Loader.DefaultAssertionStatus=nonsense HTTP/1.1" 400 157 "-" "-" "-"
172.17.0.1 - - [11/Aug/2025:12:26:20 +0000] "illa/5.0 (Windows NT 10.0; Win64; x64; rv:141.0) Gecko/20100101 Firefox/141.0" 400 157 "-" "-" "-"
```

Requests do not even start with a valid HTTP method.

This example creates a Spring Cloud Gateway Webflux server listening on port 7080.
It will send all requests to a webserver server running on port 7081.

Creating a simple nginx container is sufficient:

```
docker run -it --rm -p 7081:80 nginx
``` 

Start the cloud gateway server `mvn spring-boot:run`.

Triggering the issue is not trivial. I used [ZAP](https://www.zaproxy.org) in attack
mode with only the "Spring4Shell" injection enabled ([ZAP policy](Only-Spring4Shell.policy)) and the urls listed in [urls.txt](urls.txt).

# Workaround

If you only use CSRF tokens in the request header you can use the following workaround:

```java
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
````

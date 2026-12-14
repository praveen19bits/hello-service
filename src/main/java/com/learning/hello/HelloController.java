package com.learning.hello;

import java.time.Instant;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Returns a greeting plus the pod and node that served the request, so repeated
 * calls show Kubernetes load-balancing across replicas and nodes.
 * GREETING comes from the Helm values (ConfigMap); POD_NAME, POD_NAMESPACE and
 * NODE_NAME are injected by the shared chart through the Downward API.
 */
@RestController
@RequestMapping("/api")
public class HelloController {

	private final String greeting;
	private final String podName;
	private final String podNamespace;
	private final String nodeName;
	private final String version;

	public HelloController(
			@Value("${GREETING:Hello from hello-service}") String greeting,
			@Value("${POD_NAME:local}") String podName,
			@Value("${POD_NAMESPACE:local}") String podNamespace,
			@Value("${NODE_NAME:local}") String nodeName,
			@Value("${APP_VERSION:dev}") String version) {
		this.greeting = greeting;
		this.podName = podName;
		this.podNamespace = podNamespace;
		this.nodeName = nodeName;
		this.version = version;
	}

	@GetMapping("/hello")
	public Map<String, String> hello() {
		return Map.of(
				"message", greeting,
				"pod", podName,
				"namespace", podNamespace,
				"node", nodeName,
				"version", version,
				"time", Instant.now().toString());
	}
}

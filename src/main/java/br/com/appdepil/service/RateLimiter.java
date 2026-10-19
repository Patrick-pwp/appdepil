package br.com.appdepil.service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** Limite simples em memória (RNF-09) para o formulário público: N tentativas por chave e janela. */
@Component
public class RateLimiter {

	private final Map<String, Deque<Instant>> hits = new ConcurrentHashMap<>();

	public boolean tryAcquire(String key, int max, Duration window) {
		Instant now = Instant.now();
		Deque<Instant> q = hits.computeIfAbsent(key, k -> new ArrayDeque<>());
		synchronized (q) {
			while (!q.isEmpty() && q.peekFirst().isBefore(now.minus(window))) {
				q.pollFirst();
			}
			if (q.size() >= max) {
				return false;
			}
			q.addLast(now);
			return true;
		}
	}
}

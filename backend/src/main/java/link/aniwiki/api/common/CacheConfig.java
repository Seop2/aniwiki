package link.aniwiki.api.common;

import java.time.Duration;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.github.benmanes.caffeine.cache.Caffeine;

/** 캐시 이름마다 유지 시간을 다르게 둔다 */
@Configuration
@EnableCaching
public class CacheConfig {

	@Bean
	public CacheManager cacheManager() {
		CaffeineCacheManager manager = new CaffeineCacheManager();
		manager.registerCustomCache(CacheTtl.LIST, Caffeine.newBuilder()
				.expireAfterWrite(Duration.ofSeconds(CacheTtl.LIST_SECONDS))
				.maximumSize(2_000)
				.build());
		return manager;
	}
}

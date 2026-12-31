package com.roconmachine.governance.id.uuid;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class UuidSourceTest {

    @Test
    void v4SourceProducesVersion4() {
        assertThat(new UuidV4Source().next().version()).isEqualTo(4);
    }

    @Test
    void v7SourceProducesVersion7() {
        UUID id = new UuidV7Source().next();
        assertThat(id.version()).isEqualTo(7);
        assertThat(id.variant()).isEqualTo(2);
    }

    @Test
    void v7SourceHasNoDuplicatesUnderConcurrency() {
        UuidV7Source source = new UuidV7Source();
        Set<UUID> all = ConcurrentHashMap.newKeySet();
        int threads = 8;
        int perThread = 20_000;

        IntStream.range(0, threads)
                .mapToObj(t -> CompletableFuture.runAsync(() -> {
                    for (int i = 0; i < perThread; i++) {
                        all.add(source.next());
                    }
                }))
                .toList()
                .forEach(CompletableFuture::join);

        assertThat(all).hasSize(threads * perThread);
    }
}

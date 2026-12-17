package dev.jonkursani.hello.dto;

import java.util.List;

public record TagIdeasResponse(Long id, List<String> ideas) {
}

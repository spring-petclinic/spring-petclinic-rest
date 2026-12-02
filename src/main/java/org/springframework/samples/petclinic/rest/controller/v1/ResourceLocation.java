package org.springframework.samples.petclinic.rest.controller.v1;

import java.net.URI;

import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

final class ResourceLocation {

    private ResourceLocation() {
    }

    static URI of(String collection, Integer id) {
        String path = ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/api/{collection}/{id}").buildAndExpand(collection, id).getPath();
        return URI.create(path);
    }
}

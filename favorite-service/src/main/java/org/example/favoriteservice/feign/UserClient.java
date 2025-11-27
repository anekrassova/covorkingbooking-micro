package org.example.favoriteservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service")
public interface UserClient {
    @GetMapping("/user/getIdFromToken")
    Long getUserIdFromToken(@RequestParam("token") String token);

    @GetMapping("/user/getEmailById")
    String getEmailById(@RequestParam("id") Long id);

    @GetMapping("/user/getUsernameById")
    String getUsernameById(@RequestParam("id") Long id);
}

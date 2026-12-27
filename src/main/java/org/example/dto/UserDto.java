package org.example.dto;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
@RequiredArgsConstructor
public class UserDto {
    @EqualsAndHashCode.Include
    private final Long id;
    private final String username;
    @ToString.Exclude
    private final String password;
}

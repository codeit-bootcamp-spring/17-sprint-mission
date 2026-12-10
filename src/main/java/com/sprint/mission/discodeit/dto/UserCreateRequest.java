package com.sprint.mission.discodeit.dto;

//entity 단위가 아닌 요청 단위로 작성? protobuf의 req, res 객체 만들 때 처럼 만들면 될 듯.
public record UserCreateRequest(String username, String email, String password) {
}

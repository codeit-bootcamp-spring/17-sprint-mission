package com.sprint.mission;


import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.jcf.JCFUserService;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        JCFUserService userService = new JCFUserService();

        User user1 = userService.create("marujk9828");

        System.out.println(user1.getUserName());

        System.out.println(userService.findByAll());

        userService.update(user1.getUserId(), "user3456");

        System.out.println(user1.getUserName());

        userService.delete(user1.getUserId());

        System.out.println(userService.findByAll());
    }
}
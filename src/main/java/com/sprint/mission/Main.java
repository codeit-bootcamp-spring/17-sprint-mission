package com.sprint.mission;


import com.sprint.mission.discodeit.service.jcf.JCFUserService;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        JCFUserService userService = new JCFUserService();

        userService.create("marujk9828");

        System.out.println();
    }
}
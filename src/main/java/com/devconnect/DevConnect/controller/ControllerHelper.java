package com.devconnect.DevConnect.controller;

import java.util.ArrayList;
import java.util.List;

final class ControllerHelper {

    private ControllerHelper() {}

    static List<String> mergeSkillParams(String skill, List<String> skills) {
        List<String> combined = new ArrayList<>();
        if (skill != null) {
            combined.add(skill);
        }
        if (skills != null) {
            combined.addAll(skills);
        }
        return combined;
    }
}

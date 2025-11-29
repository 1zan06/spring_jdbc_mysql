package com.ra2.spring_jdbc_mysql.dto;

import java.util.List;

public class CustomerDataDTO {
    private Data data;

    public static class Data {
        private int count;
        private String control;
        private List<UserJsonDTO> users;

        // Constructor per defecte
        public Data() {}


        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public String getControl() {
            return control;
        }

        public void setControl(String control) {
            this.control = control;
        }

        public List<UserJsonDTO> getUsers() {
            return users;
        }

        public void setUsers(List<UserJsonDTO> users) {
            this.users = users;
        }
    }


    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }
}

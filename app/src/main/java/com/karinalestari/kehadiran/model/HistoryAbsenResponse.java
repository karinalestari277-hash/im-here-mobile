package com.karinalestari.kehadiran.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class HistoryAbsenResponse {
    @SerializedName("success")
    private boolean success;

    @SerializedName("message")
    private String message;

    @SerializedName("data")
    private List<HistoryItem> data;

    public HistoryAbsenResponse() {
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public List<HistoryItem> getData() { return data; }
//try it ainnnn
    public static class HistoryItem {

        //mucsyullll kolo ini? kok bisaa yg hapus jg bisaa omgg, OMGMGOGMOGMOGMOGMO OOW TIDAAK. MUN, OKE CUL LAJADI MASALGAHNYA IDI API PINDAH WA SULIT
        @SerializedName("id")
        private int id;

        @SerializedName("user_id")
        private int userId;

        @SerializedName("date")
        private String date;

        @SerializedName("time_in")
        private String timeIn;

        @SerializedName("time_out")
        private String timeOut;

        @SerializedName("status")
        private String status;

        @SerializedName("notes")
        private String notes;

        @SerializedName("created_at")
        private String createdAt;

        @SerializedName("updated_at")
        private String updatedAt;

        @SerializedName("user")
        private UserData user;

        // Getter
        public int getId() { return id; }
        public int getUserId() { return userId; }
        public String getDate() { return date; }
        public String getTimeIn() { return timeIn; }
        public String getTimeOut() { return timeOut; }
        public String getStatus() { return status; }
        public String getNotes() { return notes; }
        public String getCreatedAt() { return createdAt; }
        public String getUpdatedAt() { return updatedAt; }
        public UserData getUser() { return user; }

        public static class UserData {
            @SerializedName("id")
            private int id;

            @SerializedName("name")
            private String name;

            @SerializedName("email")
            private String email;

            @SerializedName("nisn")
            private String nisn;

            @SerializedName("no_absen")
            private int noAbsen;

            @SerializedName("photo")
            private String photo;

            @SerializedName("role")
            private String role;

            @SerializedName("class_id")
            private int classId;

            public int getId() { return id; }
            public String getName() { return name; }
            public String getEmail() { return email; }
            public String getNisn() { return nisn; }
            public int getNoAbsen() { return noAbsen; }
            public String getPhoto() { return photo; }
            public String getRole() { return role; }
            public int getClassId() { return classId; }
        }
    }

}

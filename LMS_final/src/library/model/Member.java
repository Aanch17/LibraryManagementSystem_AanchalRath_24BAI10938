package library.model;

import java.time.LocalDate;

public class Member {
    private String memberId;
    private String name;
    private String email;
    private String phone;
    private LocalDate joinDate;
    private boolean active;

    public Member(String memberId, String name, String email, String phone) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.joinDate = LocalDate.now();
        this.active = true;
    }

    public Member(String memberId, String name, String email, String phone,
                  LocalDate joinDate, boolean active) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.joinDate = joinDate;
        this.active = active;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDate getJoinDate() { return joinDate; }
    public boolean isActive() { return active; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setActive(boolean active) { this.active = active; }

    public String toCSV() {
        return String.join(",", memberId, name, email, phone,
                joinDate.toString(), String.valueOf(active));
    }

    public static Member fromCSV(String line) {
        String[] parts = line.split(",", 6);
        return new Member(parts[0], parts[1], parts[2], parts[3],
                LocalDate.parse(parts[4]), Boolean.parseBoolean(parts[5]));
    }

    @Override
    public String toString() {
        return String.format("%-10s %-20s %-25s %-14s  Joined: %s  %s",
                memberId, name, email, phone, joinDate, active ? "[Active]" : "[Inactive]");
    }
}

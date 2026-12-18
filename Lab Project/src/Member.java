public class Member {
    private String memberId;
    private String name;
    private String phone;
    private String memberType;

    public Member(String memberId, String name, String phone, String memberType) {
        this.memberId = memberId;
        this.name = name;
        this.phone = phone;
        this.memberType = memberType;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getMemberType() { return memberType; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setMemberType(String memberType) { this.memberType = memberType; }

    public String toFileString() {
        return memberId + "|" + name + "|" + phone + "|" + memberType;
    }

    public static Member fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length != 4) return null;
        return new Member(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim());
    }
}

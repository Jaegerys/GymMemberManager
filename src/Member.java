import java.math.BigDecimal;

/** One row of the Members table. */
public class Member {
    final int id;
    final String fullName;
    final int age;
    final String type;
    final BigDecimal fee;

    Member(int id, String fullName, int age, String type, BigDecimal fee) {
        this.id = id;
        this.fullName = fullName;
        this.age = age;
        this.type = type;
        this.fee = fee;
    }
}
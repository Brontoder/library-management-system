package specification;

import com.library.library_management_system.model.Reader;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class ReaderSpecification {
    /**
     * Поиск по имени (частичное совпадение, без учета регистра)
     */
    public static Specification<Reader> hasFirstName(String firstName) {
        return (root, query, cb) -> {
            if (firstName == null || firstName.trim().isEmpty()) return null;

            String pattern = "%" + firstName.toLowerCase() + "%";
            return cb.like(cb.lower(root.get("firstName")), pattern);
        };
    }

    /**
     * Поиск по фамилии (частичное совпадение, без учета регистра)
     */
    public static Specification<Reader> hasLastName(String lastName) {
        return (root, query, cb) -> {
            if (lastName == null || lastName.trim().isEmpty()) return null;

            String pattern = "%" + lastName.toLowerCase() + "%";
            return cb.like(cb.lower(root.get("lastName")), pattern);
        };
    }

    /**
     * Поиск по полному имени (имя + фамилия)
     * Ищет совпадение в firstName ИЛИ lastName
     */
    public static Specification<Reader> searchByFullName(String fullName) {
        return (root, query, cb) -> {
            if (fullName == null || fullName.trim().isEmpty()) return null;

            String pattern = "%" + fullName.toLowerCase() + "%";

            // Ищем в firstName
            var firstNamePredicate = cb.like(cb.lower(root.get("firstName")), pattern);
            // Ищем в lastName
            var lastNamePredicate = cb.like(cb.lower(root.get("lastName")), pattern);

            // Возвращаем OR
            return cb.or(firstNamePredicate, lastNamePredicate);
        };
    }

    /**
     * Точное совпадение по email
     */
    public static Specification<Reader> hasEmail(String email) {
        return (root, query, cb) -> {
            if (email == null || email.trim().isEmpty()) return null;

            return cb.equal(cb.lower(root.get("email")), email.toLowerCase());
        };
    }

        /**
     * Точное совпадение по номеру телефона
     */
    public static Specification<Reader> hasPhoneNumber(String phoneNumber) {
        return (root, query, cb) -> {
            if (phoneNumber == null || phoneNumber.trim().isEmpty()) return null;

            return cb.equal(root.get("phoneNumber"), phoneNumber);
        };
    }

    /**
     * Читатели, зарегистрированные в диапазоне дат
     */
    public static Specification<Reader> registeredBetween(LocalDateTime from, LocalDateTime to) {
        return (root, query, cb) -> {
            if (from == null && to == null) return null;

            if (from != null && to != null) {
                return cb.between(root.get("registrationDate"), from, to);
            } else if (from != null) {
                return cb.greaterThanOrEqualTo(root.get("registrationDate"), from);
            } else {
                return cb.lessThanOrEqualTo(root.get("registrationDate"), to);
            }
        };
    }
}

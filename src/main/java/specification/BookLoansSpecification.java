package specification;

import com.library.library_management_system.model.BookLoans;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class BookLoansSpecification {

    public static Specification<BookLoans> hasReaderId(Long readerId) {
        return (root, query, cb) ->
                readerId == null ? null :
                        cb.equal(root.get("reader").get("id"), readerId);
    }

    public static Specification<BookLoans> hasBookId(Long bookId) {
        return (root, query, cb) ->
                bookId == null ? null :
                        cb.equal(root.get("book").get("id"), bookId);
    }

    public static Specification<BookLoans> borrowDateAfter(LocalDate dateFrom) {
        return (root, query, cb) ->
                dateFrom == null ? null :
                        cb.greaterThanOrEqualTo(root.get("borrowDate"), dateFrom);
    }

    public static Specification<BookLoans> borrowDateBefore(LocalDate dateTo) {
        return (root, query, cb) ->
                dateTo == null ? null :
                        cb.lessThanOrEqualTo(root.get("borrowDate"), dateTo);
    }

    public static Specification<BookLoans> isReturned(Boolean returned) {
        return (root, query, cb) -> {
            if (returned == null) return null;

            if (returned) {
                return cb.isNotNull(root.get("returnDate"));
            } else {
                return cb.isNull(root.get("returnDate"));
            }
        };
    }

    public static Specification<BookLoans> isOverdue(Boolean overdue) {
        return (root, query, cb) -> {
            if (overdue == null) return null;

            if (overdue) {
                return cb.and(
                        cb.isNull(root.get("returnDate")),
                        cb.lessThan(root.get("dueDate"), LocalDate.now())
                );
            } else {
                return cb.or(
                        cb.isNotNull(root.get("returnDate")),
                        cb.greaterThanOrEqualTo(root.get("dueDate"), LocalDate.now())
                );
            }
        };
    }
}

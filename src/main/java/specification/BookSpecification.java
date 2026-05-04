package specification;

import com.library.library_management_system.model.Book;
import org.springframework.data.jpa.domain.Specification;




public class BookSpecification {

    public static Specification<Book> hasTitle(String title) {
        return (root, query, cb) ->
                title == null ? null :
                        cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%");
    }

    public static Specification<Book> hasAuthor(String author) {
        return (root, query, cb) ->
                author == null ? null :
                        cb.like(cb.lower(root.get("author")), "%" + author.toLowerCase() + "%");
    }

    public static Specification<Book> publicationYearAfter(Integer startYear) {
        return (root, query, cb) ->
                startYear == null ? null :
                        cb.greaterThanOrEqualTo(root.get("publicationYear"),startYear);
    }

    public static Specification<Book> publicationYearBefore(Integer endYear) {
        return (root, query,cb) ->
                endYear == null ? null :
                        cb.lessThanOrEqualTo(root.get("publicationYear"), endYear);

    }

    public static Specification<Book> isAvailable(Boolean isAvailable) {
        return (root, query, cb) -> {
            if (isAvailable == null) return null;

            if (isAvailable) {
                return cb.greaterThan(root.get("availableCopies"), 0);

            } else {
                return cb.equal(root.get("availableCopies"),0);
            }
        };
    }

}




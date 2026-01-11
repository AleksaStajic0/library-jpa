package com.library.management.main;

import jakarta.persistence.*;
import jakarta.persistence.criteria.*;
import com.library.management.entity.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class app {
    private static EntityManagerFactory emf;
    private static EntityManager em;

    public static void main(String[] args) {
        try {
            emf = Persistence.createEntityManagerFactory("libraryPU");
            em = emf.createEntityManager();

            System.out.println("Starting...");

            insertSampleData();
            demonstrateQueries();

            System.out.println("completed successfully!");

        } catch (Exception e) {
            System.err.println("error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (em != null) em.close();
            if (emf != null) emf.close();
        }
    }

    private static void insertSampleData() {
        em.getTransaction().begin();
        try {
            // Create authors
            Author author1 = new Author();
            author1.setName("George Orwell");
            author1.setBirthYear(1903);
            author1.setBiography("English novelist and essayist, journalist and critic.");
            em.persist(author1);

            Author author2 = new Author();
            author2.setName("Jane Austen");
            author2.setBirthYear(1775);
            author2.setBiography("English novelist known for her wit and social commentary.");
            em.persist(author2);

            Author author3 = new Author();
            author3.setName("J.K. Rowling");
            author3.setBirthYear(1965);
            author3.setBiography("British author, best known for the Harry Potter series.");
            em.persist(author3);
            // Create books
            Book book1 = new Book("1984", "978-0-452-28423-4", 1949, 5);
            book1.addAuthor(author1);
            em.persist(book1);

            Book book2 = new Book("Pride and Prejudice", "978-0-14-143951-8", 1813, 3);
            book2.addAuthor(author2);
            em.persist(book2);

            Book book3 = new Book("Harry Potter and the Philosopher's Stone", "978-0-7475-3269-9", 1997, 8);
            book3.addAuthor(author3);
            em.persist(book3);
            // Create members
            Member member1 = new Member("John Doe", "john@example.com", "+381-123-456-789",
                    LocalDate.now().minusMonths(6), MembershipType.PREMIUM);
            em.persist(member1);

            Member member2 = new Member("Jane Smith", "jane@example.com", "+381-987-654-321",
                    LocalDate.now().minusMonths(3), MembershipType.BASIC);
            em.persist(member2);

            Member member3 = new Member("Bob Johnson", "bob@example.com", "+381-555-123-456",
                    LocalDate.now().minusMonths(1), MembershipType.STUDENT);
            em.persist(member3);

            // Create librarians
            Librarian librarian1 = new Librarian("Alice Wilson", "alice@library.com", "+381-111-222-333",
                    "LIB001", new BigDecimal("45000"), LocalDate.now().minusYears(2));
            em.persist(librarian1);

            Librarian librarian2 = new Librarian("David Brown", "david@library.com", "+381-444-555-666",
                    "LIB002", new BigDecimal("52000"), LocalDate.now().minusYears(5));
            em.persist(librarian2);

            // Create loans with due dates
            Loan loan1 = new Loan(member1, book1, LocalDate.now().minusDays(7), LocalDate.now().plusDays(23));
            loan1.setNotes("First loan for this member");
            book1.loanCopy();
            em.persist(loan1);

            Loan loan2 = new Loan(member2, book2, LocalDate.now().minusDays(5), LocalDate.now().plusDays(25));
            book2.loanCopy();
            em.persist(loan2);

            // Create a returned loan
            Loan loan3 = new Loan(member3, book3, LocalDate.now().minusDays(20), LocalDate.now().minusDays(5));
            loan3.returnBook();
            book3.loanCopy();
            book3.returnCopy();
            em.persist(loan3);

            // Create an overdue loan
            Loan loan4 = new Loan(member1, book2, LocalDate.now().minusDays(35), LocalDate.now().minusDays(5));
            loan4.setNotes("Overdue loan - contact member");
            book2.loanCopy();
            em.persist(loan4);

            em.getTransaction().commit();
            System.out.println("Sample data inserted successfully!");

        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        }
    }
    private static void demonstrateQueries() {
        System.out.println("DEMONSTRATING QUERIES");
        System.out.println("=".repeat(50));

        System.out.println("\nSimple Query All Members");
        Query query = em.createQuery("SELECT m FROM Member m");
        List<Member> members = query.getResultList();
        members.forEach(m -> System.out.printf("Member: %s (%s) - %s%n",
                m.getName(), m.getEmail(), m.getMembershipType()));

        System.out.println("\nTypedQuery Available Books");
        TypedQuery<Book> typedQuery = em.createQuery(
                "SELECT b FROM Book b WHERE b.availableCopies > 0", Book.class);
        List<Book> availableBooks = typedQuery.getResultList();
        availableBooks.forEach(b -> System.out.printf("Available: %s (Copies: %d/%d)%n",
                b.getTitle(), b.getAvailableCopies(), b.getTotalCopies()));

        System.out.println("\nNamedQuery All Members");
        TypedQuery<Member> namedQuery = em.createNamedQuery("Member.findAll", Member.class);
        List<Member> allMembers = namedQuery.getResultList();
        allMembers.forEach(m -> System.out.printf("NamedQuery Member: %s%n", m.getName()));

        System.out.println("\nNamedQuery Active Loans");
        TypedQuery<Loan> activeLoans = em.createNamedQuery("Loan.findActive", Loan.class);
        List<Loan> active = activeLoans.getResultList();
        System.out.printf("Active loans count: %d%n", active.size());
        active.forEach(l -> System.out.printf("  - %s borrowed '%s' on %s%n",
                l.getMember().getName(), l.getBook().getTitle(), l.getLoanDate()));

        System.out.println("\nCriteria API Premium Members");
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Member> criteriaQuery = cb.createQuery(Member.class);
        Root<Member> root = criteriaQuery.from(Member.class);

        criteriaQuery.select(root)
                .where(cb.equal(root.get("membershipType"), MembershipType.PREMIUM));

        TypedQuery<Member> criteriaTypedQuery = em.createQuery(criteriaQuery);
        List<Member> premiumMembers = criteriaTypedQuery.getResultList();
        premiumMembers.forEach(m -> System.out.printf("Premium Member: %s%n", m.getName()));


        System.out.println("\nComplex Query Active Loans with Details");
        String complexQuery = "SELECT m.name, b.title, l.loanDate, l.dueDate " +
                "FROM Member m " +
                "JOIN m.loans l " +
                "JOIN l.book b " +
                "WHERE l.returned = false " +
                "ORDER BY l.dueDate ASC";

        Query joinQuery = em.createQuery(complexQuery);
        List<Object[]> results = joinQuery.getResultList();
        results.forEach(result -> {
            System.out.printf("Member: %s | Book: %s | Loaned: %s | Due: %s%n",
                    result[0], result[1], result[2], result[3]);
        });


        System.out.println("\nBooks with Authors mtm");
        String bookAuthorQuery ="SELECT b.title, a.name, b.publishYear " +
                "FROM Book b " +
                "JOIN b.authors a " +
                "WHERE b.publishYear > 1900 " +
                "ORDER BY b.publishYear DESC";

        Query baQuery = em.createQuery(bookAuthorQuery);
        List<Object[]> bookAuthorResults = baQuery.getResultList();
        bookAuthorResults.forEach(result -> {
            System.out.printf("'%s' by %s (%s)%n", result[0], result[1], result[2]);
        });

        // 8. Overdue Loans
        System.out.println("\nOverdue Loans");
        TypedQuery<Loan> overdueQuery = em.createNamedQuery("Loan.findOverdue", Loan.class);
        List<Loan> overdueLoans = overdueQuery.getResultList();
        if (overdueLoans.isEmpty()) {
            System.out.println("No overdue loans found.");
        } else {
            overdueLoans.forEach(l -> System.out.printf("OVERDUE: %s has '%s' (Due: %s, %d days overdue)%n",
                    l.getMember().getName(), l.getBook().getTitle(),
                    l.getDueDate(), l.getDaysOverdue()));
        }
    }
}
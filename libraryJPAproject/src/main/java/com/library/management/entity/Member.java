package com.library.management.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "member")
@NamedQueries({
        @NamedQuery(name = "Member.findAll", query = "SELECT m FROM Member m"),
        @NamedQuery(name = "Member.findByMembershipType",
                query = "SELECT m FROM Member m WHERE m.membershipType = :type")
})
public class Member extends Person {
    @Column(name = "membership_date")
    private LocalDate membershipDate;

    @Column(name = "membership_type", length = 50)
    @Enumerated(EnumType.STRING)
    private MembershipType membershipType;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Loan> loans = new ArrayList<>();

    // Constructors
    public Member() {}

    public Member(String name, String email, String phone,
                  LocalDate membershipDate, MembershipType membershipType) {
        super(name, email, phone);
        this.membershipDate = membershipDate;
        this.membershipType = membershipType;
    }

    // Getters and Setters
    public LocalDate getMembershipDate() { return membershipDate; }
    public void setMembershipDate(LocalDate membershipDate) {
        this.membershipDate = membershipDate;
    }

    public MembershipType getMembershipType() { return membershipType; }
    public void setMembershipType(MembershipType membershipType) {
        this.membershipType = membershipType;
    }

    public List<Loan> getLoans() { return loans; }
    public void setLoans(List<Loan> loans) { this.loans = loans; }

    // Helper method
    public void addLoan(Loan loan) {
        loans.add(loan);
        loan.setMember(this);
    }
}
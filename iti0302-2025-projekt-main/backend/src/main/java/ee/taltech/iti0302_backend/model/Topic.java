package ee.taltech.iti0302_backend.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "topics")
@Getter
@Setter
public class Topic {
    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;


    @Column(nullable = false)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant betDeadline;

    private Boolean outcome;

    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Bet> bets = new ArrayList<>();


    @Transient
    public int getTotalBets() {
        return bets.size();
    }

    @Transient
    public long getParticipants() {
        return bets.stream().map(bet -> bet.getUser().getUsername()).distinct().count();
    }

    @Transient
    public int getTotalAmount() {
        return bets.stream().mapToInt(Bet::getAmount).sum();
    }

    @Transient
    public int getTrueBets() {
        return (int) bets.stream().filter(b -> Boolean.TRUE.equals(b.getOutcome())).count();
    }

    @Transient
    public int getFalseBets() {
        return getTotalBets() - getTrueBets();
    }

    @Transient
    public int getTrueAmount() {
        return bets.stream()
                   .filter(b -> Boolean.TRUE.equals(b.getOutcome()))
                   .mapToInt(Bet::getAmount)
                   .sum();
    }

    @Transient
    public int getFalseAmount() {
        return getTotalAmount() - getTrueAmount();
    }

    @Transient
    public double getCoefficientTrue() {
        return getTrueAmount() > 0 ? (double) getTotalAmount() / getTrueAmount() : 0.0;
    }

    @Transient
    public double getCoefficientFalse() {
        return getFalseAmount() > 0 ? (double) getTotalAmount() / getFalseAmount() : 0.0;
    }

    @Transient
    public double getCoefficientForOutcome(Boolean betOutcome) {
        if (betOutcome == null) return 0.0;

        return betOutcome ? getCoefficientTrue() : getCoefficientFalse();

    }
}

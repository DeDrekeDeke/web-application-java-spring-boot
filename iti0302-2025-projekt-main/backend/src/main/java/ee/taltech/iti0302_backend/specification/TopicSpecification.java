package ee.taltech.iti0302_backend.specification;

import org.springframework.data.jpa.domain.Specification;

import ee.taltech.iti0302_backend.model.Bet;
import ee.taltech.iti0302_backend.model.Topic;
import ee.taltech.iti0302_backend.payload.request.GetTopicRequest;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import lombok.experimental.UtilityClass;

@UtilityClass
public class TopicSpecification {
    private static final String USERNAME_FIELD = "username";
    private static final String DEADLINE_FIELD = "betDeadline";
    private static final String AMOUNT_FIELD = "amount";

    public static Specification<Topic> participantStatus(String username, Boolean participating) {
        return (root, query, cb) -> {
            if (username == null || participating == null) {
                return null;
            }
            Join<Topic, Bet> bets = root.join("bets", JoinType.LEFT);

            bets.on(cb.equal(bets.get("user").get(USERNAME_FIELD), username));
            if (participating) {
                return cb.isNotNull(bets.get("id"));
            }
            return cb.isNull(bets.get("id"));

        };

    }

    public static Specification<Topic> ended(Boolean ended) {
        return (root, query, cb) -> {
            if (ended == null) {
                return null;
            }

            if (ended) {
                return cb.lessThan(root.get(DEADLINE_FIELD), cb.currentTimestamp());
            }
            return cb.greaterThan(root.get(DEADLINE_FIELD), cb.currentTimestamp());
        };
    }

    public static Specification<Topic> createdByUser(String username, Boolean created) {
        return (root, query, cb) -> {
            if (created == null) {
                return null;
            }

            if (created) {
                return cb.equal(root.get("author").get(USERNAME_FIELD), username);
            }
            return cb.notEqual(root.get("author").get(USERNAME_FIELD), username);

        };
    }

    public static Specification<Topic> fetchBetsAndUsers() {
        return (root, query, cb) -> {
            if (Topic.class.equals(query.getResultType())) {
                root.fetch("bets", JoinType.LEFT).fetch("user", JoinType.LEFT);
                query.distinct(true);
            }
            return null;
        };
    }

    public static Specification<Topic> sortBy(GetTopicRequest.Sort sort, Boolean descending) {
        return (root, query, cb) -> {

            Join<Topic, Bet> bets = null;
            Expression<?> orderExpr = null;

            if (sort != null) {
                switch (sort) {

                    case PARTICIPANTS:
                        bets = root.join("bets", JoinType.LEFT);
                        orderExpr = cb.countDistinct(bets.get("user").get("id"));
                        break;

                    case TOTAL_BET:
                        bets = root.join("bets", JoinType.LEFT);
                        orderExpr = cb.coalesce(cb.sum(bets.get(AMOUNT_FIELD)), 0L);
                        break;

                    case COEFFICIENT:
                        bets = root.join("bets", JoinType.LEFT);

                        Expression<Long> total = cb.sum(bets.get(AMOUNT_FIELD));

                        Expression<Long> trueAmount = cb.sum(
                                cb.<Long>selectCase()
                                        .when(cb.isTrue(bets.get("outcome")), bets.get(AMOUNT_FIELD))
                                        .otherwise(0L));

                        orderExpr = cb.quot(total, trueAmount);
                        break;

                    case CREATED:
                        orderExpr = root.get("createdAt");
                        break;

                    case DEADLINE:
                        orderExpr = root.get(DEADLINE_FIELD);
                        break;
                }
            }

            if (bets != null)
                query.groupBy(root.get("id"));

            if (orderExpr != null)
                query.orderBy(Boolean.TRUE.equals(descending) ? cb.desc(orderExpr) : cb.asc(orderExpr));

            return null;
        };
    }
}

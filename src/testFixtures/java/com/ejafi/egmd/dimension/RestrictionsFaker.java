package com.ejafi.egmd.dimension;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import net.datafaker.Faker;

final class RestrictionsFaker {
    private final Set<Restriction> restrictions = EnumSet.noneOf(Restriction.class);

    RestrictionsFaker(Faker faker) {
        Arrays.stream(Restriction.values())
                .filter(restriction -> faker.bool().bool())
                .forEach(restrictions::add);
    }

    RestrictionsFaker withRestriction(Restriction required) {
        restrictions.add(required);
        return this;
    }

    RestrictionsFaker withoutRestriction(Restriction excluded) {
        restrictions.remove(excluded);
        return this;
    }

    Set<Restriction> generate() {
        return Set.copyOf(restrictions);
    }
}

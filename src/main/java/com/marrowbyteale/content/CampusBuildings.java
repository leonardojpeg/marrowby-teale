package com.marrowbyteale.content;

import java.util.Set;

/** The campus buildings a chapter can live in (design §4.5, §8.3; D190, D191). */
public final class CampusBuildings {

    public static final Set<String> KEYS = Set.of("annex", "depot", "head-office", "greenhouse", "archive",
            "gatehouse", "lab");

    private CampusBuildings() {
    }
}

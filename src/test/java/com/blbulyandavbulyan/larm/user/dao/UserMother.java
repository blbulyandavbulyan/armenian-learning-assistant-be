package com.blbulyandavbulyan.larm.user.dao;

import java.util.UUID;

public interface UserMother {

    /**
     * User from insert-test-user.sql.
     */
    interface TestUser {
        UUID ID = UUID.fromString("5a5a5a5a-0000-0000-0000-000000000001");
    }

    /**
     * User from insert-other-user-learning-enrolment.sql.
     */
    interface OtherUser {
        UUID ID = UUID.fromString("5a5a5a5a-0000-0000-0000-000000000002");
    }
}

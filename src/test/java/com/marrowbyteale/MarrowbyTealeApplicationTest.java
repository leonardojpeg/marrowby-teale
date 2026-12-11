package com.marrowbyteale;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Plain unit test of the main class (design §3.2): no Spring context, no Docker. */
class MarrowbyTealeApplicationTest {

    @Test
    void isTheSpringBootApplicationAtThePackageRoot() {
        assertThat(MarrowbyTealeApplication.class).hasAnnotation(SpringBootApplication.class);
        assertThat(MarrowbyTealeApplication.class.getPackageName()).isEqualTo("com.marrowbyteale");
    }

    @Test
    void hasAPublicStaticMainMethod() throws NoSuchMethodException {
        Method main = MarrowbyTealeApplication.class.getMethod("main", String[].class);

        assertThat(Modifier.isStatic(main.getModifiers())).isTrue();
        assertThat(main.getReturnType()).isEqualTo(void.class);
    }
}

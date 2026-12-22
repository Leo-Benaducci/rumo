package br.com.lbenaducci.rumo.features.category.domain.models.valueobjects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CategoryIdTest {
  private static final String VALID_UUID = "01a298e3-fd64-739b-b285-d985e2636ff7";

  @Nested
  class Constructor {
    @Test
    void givenNullShouldThrowException() {
      assertThatNullPointerException()
          .isThrownBy(() -> new CategoryId(null))
          .withMessage("CategoryId cannot be null");
    }

    @Test
    void givenInvalidVariantShouldThrowException() {
      final UUID id = UUID.fromString("01890a5d-ac96-774b-7cce-b302099a8057");
      assertThatIllegalArgumentException()
          .isThrownBy(() -> new CategoryId(id))
          .withMessage("CategoryId must be a UUID with variant 2");
    }

    @Test
    void givenInvalidVersionShouldThrowException() {
      final UUID id = UUID.fromString("c79ba7d6-868a-4088-9ba7-d6868a9088ca");
      assertThatIllegalArgumentException()
          .isThrownBy(() -> new CategoryId(id))
          .withMessage("CategoryId must be a UUID v7");
    }

    @Test
    void givenValidUUIDShouldInstantiate() {
      final UUID id = UUID.fromString(VALID_UUID);
      final CategoryId result = new CategoryId(id);
      assertThat(result.value()).isEqualTo(id);
    }
  }

  @Nested
  class Generate {
    @Test
    void whenCallTwoTimesShouldGenerateDifferentValues() {
      final CategoryId first = CategoryId.generate();
      final CategoryId second = CategoryId.generate();
      assertThat(first).isNotEqualTo(second);
    }
  }

  @Nested
  class Default {
    @Test
    void shouldKeepFixedValue() {
      final UUID expected = UUID.fromString("01a29dce-8d66-745a-b016-c5f107182d18");
      assertThat(CategoryId.DEFAULT.value()).isEqualTo(expected);
    }
  }

  @Nested
  class Equals {
    @Test
    void givenSameValueShouldBeEqual() {
      final CategoryId first = new CategoryId(UUID.fromString(VALID_UUID));
      final CategoryId second = new CategoryId(UUID.fromString(VALID_UUID));
      assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

    @Test
    void givenDifferentValueShouldBeNotEqual() {
      final CategoryId first = new CategoryId(UUID.fromString(VALID_UUID));
      final CategoryId second =
          new CategoryId(UUID.fromString("01a2990b-9838-7221-b33e-1422d13996e3"));
      assertThat(first).isNotEqualTo(second);
    }
  }
}

package br.com.lbenaducci.rumo.features.category.domain.models.entities;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.lbenaducci.rumo.features.category.domain.models.datatypes.Appearance;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryId;
import br.com.lbenaducci.rumo.features.category.domain.models.valueobjects.CategoryName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CategoryTest {
  @Nested
  class CreateDefault {
    @Test
    void shouldCreateWithDefaultId() {
      final Category result = Category.createDefault();
      assertThat(result.id()).isEqualTo(CategoryId.DEFAULT);
    }

    @Test
    void shouldCreateWithDefaultData() {
      final Category result = Category.createDefault();
      assertThat(result.name()).isEqualTo(CategoryName.DEFAULT);
      assertThat(result.description()).isNull();
      assertThat(result.appearance()).isEqualTo(Appearance.DEFAULT);
    }
  }

  @Nested
  class Equals {
    @Test
    void givenSameIdShouldBeEqual() {
      final Category first = Category.createDefault();
      final Category second = Category.createDefault();
      assertThat(first).isNotSameAs(second).isEqualTo(second).hasSameHashCodeAs(second);
    }
  }
}

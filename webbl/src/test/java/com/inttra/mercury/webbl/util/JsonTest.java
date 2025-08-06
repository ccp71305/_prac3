package com.inttra.mercury.webbl.util;

import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.Test;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


class JsonTest {

    static class Dummy {
        public String foo;

        public Dummy() {
        }

        public Dummy(String foo) {
            this.foo = foo;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Dummy)) return false;
            return Objects.equals(foo, ((Dummy) o).foo);
        }
    }

    @Test
    void toJsonString_null_returnsEmptyObj() {
        assertThat(Json.toJsonString(null)).isEqualTo(Json.EMPTY_OBJ);
    }

    @Test
    void toJsonStringPretty_null_returnsEmptyObj() {
        assertThat(Json.toJsonStringPretty(null)).isEqualTo(Json.EMPTY_OBJ);
    }

    @Test
    void toJsonString_and_toJsonStringPretty_validObject() {
        Dummy d = new Dummy("bar");
        String json = Json.toJsonString(d);
        assertThat(json).contains("foo");
        String pretty = Json.toJsonStringPretty(d);
        assertThat(pretty).contains("foo").contains("\n");
    }

    @Test
    void toJsonString_throwsRuntimeException_onError() {
        Object obj = new Object() {
            // Jackson can't serialize this due to circular reference
            public final Object self = this;
        };
        assertThatThrownBy(() -> Json.toJsonString(obj)).isInstanceOf(RuntimeException.class);
    }

    @Test
    void toJsonStringPretty_throwsRuntimeException_onError() {
        Object obj = new Object() {
            public final Object self = this;
        };
        assertThatThrownBy(() -> Json.toJsonStringPretty(obj)).isInstanceOf(RuntimeException.class);
    }

    @Test
    void fromJsonString_valid() {
        String json = "{\"foo\":\"bar\"}";
        Dummy d = Json.fromJsonString(json, Dummy.class);
        assertThat(d.foo).isEqualTo("bar");
    }

    @Test
    void fromJsonString_nullOrEmpty_throws() {
        assertThatThrownBy(() -> Json.fromJsonString(null, Dummy.class))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Json.fromJsonString("", Dummy.class))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void fromJsonString_invalidJson_throwsUncheckedIOException() {
        assertThatThrownBy(() -> Json.fromJsonString("{foo:bar}", Dummy.class))
                .isInstanceOf(UncheckedIOException.class);
    }

    @Test
    void fromJsonArrayString_valid() {
        String json = "[{\"foo\":\"a\"},{\"foo\":\"b\"}]";
        List<Dummy> list = Json.fromJsonArrayString(json, new TypeReference<List<Dummy>>() {
        });
        assertThat(list).hasSize(2);
        assertThat(list.get(0).foo).isEqualTo("a");
    }

    @Test
    void fromJsonArrayString_nullOrEmpty_throws() {
        assertThatThrownBy(() -> Json.fromJsonArrayString(null, new TypeReference<List<Dummy>>() {
        }))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Json.fromJsonArrayString("", new TypeReference<List<Dummy>>() {
        }))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void fromJsonArrayString_invalidJson_throwsUncheckedIOException() {
        assertThatThrownBy(() -> Json.fromJsonArrayString("[foo]", new TypeReference<List<Dummy>>() {
        }))
                .isInstanceOf(UncheckedIOException.class);
    }

    @Test
    void toJsonString_and_fromJsonString_withMap() {
        Map<String, Object> map = Map.of("a", 1, "b", "c");
        String json = Json.toJsonString(map);
        Map<String, Object> result = Json.fromJsonString(json, Map.class);
        assertThat(result).containsEntry("a", 1).containsEntry("b", "c");
    }
}
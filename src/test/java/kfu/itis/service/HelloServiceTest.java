package kfu.itis.service;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class HelloServiceTest {

    private final HelloService helloService = new HelloService();

    @Test
    public void sayHello_WithName_ReturnsFormattedString() {
        String result = helloService.sayHello("World");
        assertThat(result).isEqualTo("Hello, World");
    }

    @Test
    public void sayHello_WithNullName_ReturnsHelloNull() {
        String result = helloService.sayHello(null);
        assertThat(result).isEqualTo("Hello, null");
    }

    @Test
    public void sayHello_WithEmptyString_ReturnsHelloWithEmpty() {
        String result = helloService.sayHello("");
        assertThat(result).isEqualTo("Hello, ");
    }
}
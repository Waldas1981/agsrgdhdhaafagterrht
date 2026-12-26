using Xunit;
using SampleApp;

public class CalculatorTests
{
    [Fact]
    public void Add_ReturnsSum() => Assert.Equal(5, Calculator.Add(2, 3));

    [Fact]
    public void Multiply_ReturnsProduct() => Assert.Equal(12, Calculator.Multiply(3, 4));
}

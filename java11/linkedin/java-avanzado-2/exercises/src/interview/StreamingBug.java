package interview;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;
/*
Program to inventory the number of items located in generalized locations
Output currently is:
Item[name=Table, quantity=12]
Item[name=Shelf, quantity=12]
Item[name=Box, quantity=12]
Item[name=Cart, quantity=12]

Business Wants:
Box: 30
Cart: 21
Shelf: 6
Table: 35

Three issues:
  - For some reason all of the counts are "12"
  - Business wanted them sorted alphabetically
  - They want the output to be in a slightly more human-readable format
*/
public class StreamingBug {
    public static void main(String[] args) {
        List<Item> items = Arrays.asList(
                new Item("Shelf", 1),
                new Item("Box", 15),
                new Item("Table", 15),
                new Item("Cart", 3),
                new Item("Table", 20),
                new Item("Box", 10),
                new Item("Shelf", 3),
                new Item("Box", 5),
                new Item("Cart", 9),
                new Item("Shelf", 2),
                new Item("Cart", 3),
                new Item("Cart", 6)
        );
        /*items.stream()
                .collect(Collectors.groupingBy(Item::name))
                .values().stream()
                .map(list -> {
                    String name = list.stream().map(Item::name).distinct().collect(
                            StringBuilder::new,
                            StringBuilder::append,
                            StringBuilder::append
                    ).toString();
                    long count = items.stream().mapToLong(Item::quantity).count();
                    return new Item(name, count);
                })
                .sorted(Comparator.comparing(Item::quantity))
                .forEach(System.out::println);*/

        items.stream()
                .collect(Collectors.groupingBy(Item::name, TreeMap::new, Collectors.summingLong(Item::quantity)))
                .forEach((name, quantity) -> System.out.println(name + ": " + quantity));
    }
    record Item(String name, long quantity) {
    }
}
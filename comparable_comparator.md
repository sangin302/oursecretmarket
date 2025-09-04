# 📄 Comparable, Comparator
&nbsp;  
&nbsp;  
&nbsp;  

## 공통점

객체 정렬에 필요한 메서드 정의한 인터페이스로 정렬 기준을 제공하는 것이 목적
&nbsp;  
&nbsp;  
&nbsp;  

## Comparable

- **자기 자신과 다른 객체를 비교**하는 기준을 **클래스 내부에 직접 정의**하는 방식
- `compareTo()` 메서드를 구현해야 함
- 즉, "이 클래스의 기본 정렬 기준은 이것!" 하고 **객체 자신이 알고 있는 경우**에 사용

```java
class Person implements Comparable<Person> {
		private int age;
		
		@Override
		public int compareTo(Person other) {
        return this.age - other.age; // 나이를 기준으로 오름차순 정렬
    }
}
```

→ `Collections.sort(list)` 하면 자동으로 `compareTo`가 호출됨

```java
자신이 더 크면: 양수
같으면: 0
자신이 더 작으면: 음수
```

비교 결과는 위와 같다

이를 정렬에 활용하면 선행 원소가 자기 자신이 되고 후행 원소가 매개 변수 o가 된다
&nbsp;  
&nbsp;  
&nbsp;  

## Comparator

- **외부에서 별도의 비교 기준을 정의**하는 방식
- `compare(o1, o2)` 메서드를 구현해야 함
- 같은 클래스라도 상황에 따라 여러 정렬 기준을 만들 수 있음

```java
class PersonAgeComparator implements Comparator<Person> {
    @Override
    public int compare(Person p1, Person p2) {
        return p1.getAge() - p2.getAge();
    }
}

class PersonNameComparator implements Comparator<Person> {
    @Override
    public int compare(Person p1, Person p2) {
        return p1.getName().compareTo(p2.getName());
    }
}
```

Comparator는 compare 메서드를 가지고 o1, o2 비교해 양수, 0, 음수를 반환한다

**자기 자신의 상태가 어떠하든 상관없이 인자 2개를 비교**한다

이를 정렬에 적용하면 선행 원소가 o1, 후행 원소가 o2가 된다

Comparator의 비교 기능은 이를 호출한 레퍼런스와 관계 없이 인자로 들어온 매개변수 2개를 비교하기 때문에 **익명 객체로 활용**하는 경우가 더 많다. 단지 정렬 기준용으로 이름 없는 클래스를 만든 것일 뿐이다.

**따라서 람다 익명 객체로 단순화**할 수 있다!

```java
public static Comparator<Student> comp = new Comparator<Student>() {
		@Override
		public int compare(Student o1, Student o2) {
				return o1.ban - o2.ban;
		}
}
```

```java
public static Comparator<Student> comp = (o1, o2) -> o1.ban - o2.ban;
```
&nbsp;  
&nbsp;  
&nbsp;  


## 가장 큰 차이

- **Comparable**: 자기 자신(`this`)과 (파라미터로 들어오는) 다른 객체를 비교 → 클래스 내부에 "기본 정렬 기준"을 넣음
- **Comparator**: 자기 자신의 상태와 상관없이 파라미터로 들어오는 두 객체(`o1`, `o2`)를 비교 → 클래스 외부에서 "추가 정렬 기준"을 정의
- **Comparable**은 **lang** 패키지 → import 필요 X, **Comparator**은 **util** 패키지 → import 해야함
&nbsp;  
&nbsp;  
&nbsp;  


## 코드 예시 - Comparable

```java
class Solution {
		static class Product implements Comparable<Product> {
				int id;
				int category;
				int company;
				int price;
				
				public Product (int id, int category, int company, int price) {
						this.id = id;
						this.category = category;
						this.company = company;
						this.price = price;
				}
				
				@Override
				public int compareTo(Product o) {
						return this.price == o.price ? this.id - o.id : this.price - o.price;
				}
		}	
}
```

### `Product`  객체의 정렬 기준?

`return this.price == o.price ? this.id - o.id : this.price - o.price;` 

- 우선 `price`  기준으로 오름차순 정렬
    - `this.price - o.price`  → 가격이 낮은 상품이 앞으로
- 가격이 같다면 `id`  기준으로 오름차순 정렬
    - `this.id - o.id`  → 같은 가격의 상품들 중에서는 `id` 값이 작은 상품이 앞으로
&nbsp;  
&nbsp;  
&nbsp;  


---

## Stream과 Comparable

`Stream.sorted()` 메서드는 인자가 없을 때 내부적으로 `Comparable`을 구현한 객체의 `compareTo` 기준을 사용한다

따라서 클래스가 `Comparable`을 구현해서 정렬 기준을 미리 정해놨다면 `sorted()`만 호출해도 그 기준대로 정렬된다

```java
class Product implements Comparable<Product> {
		int id;
		int price;
		
		public Product(int id, int price) {
				this.id = id;
				this.price = price;
		}
		
		@Override
		public int compareTo(Product o) {
				return this.price - o.price; // 가격 오름차순
		}
}

public class Main {
		public static void main(String[] args) {
				List<Product> products = List.of(
						new Product(1, 300),
						new Product(2, 100),
						new Product(3, 200)
				);
				
				// Comparable 기준(가격 오름차순)으로 정렬된다
				List<Product> sorted = products.stream()
																				.sorted()
																				.toList();
																				
				sorted.forEach(p -> System.out.println(p.id + " : " + p.price));
		}
}
```

```bash
// 출력 결과
2 : 100
3 : 200
1 : 300
```
&nbsp;  
&nbsp;  
&nbsp;  


## 정리

- `stream.sorted()` → `Comparable.compareTo` 기준 사용 (이미 클래스 내부에 정의돼 있으면 `Comparator` 필요 없음)
- `stream.sorted(Comparator)` → 외부에서 다른 기준으로 정렬하고 싶을 때 사용

즉, **클래스에 "기본 정렬 기준"이 있다면 `sorted()`만으로 충분**하다
&nbsp;  
&nbsp;  
&nbsp;  


---

### 참고

https://docs.oracle.com/javase/8/docs/api/java/lang/Comparable.html#method.summary

https://docs.oracle.com/javase/8/docs/api/java/util/Comparator.html#method.summary

[https://hsb422.tistory.com/entry/자바-PART심화-문법](https://hsb422.tistory.com/entry/%EC%9E%90%EB%B0%94-PART%EC%8B%AC%ED%99%94-%EB%AC%B8%EB%B2%95)

https://st-lab.tistory.com/243
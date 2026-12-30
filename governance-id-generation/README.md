# governance-id-generation: usage guide

ID format: `{serviceId}-{instanceId}-{uuid}`, for example `0042-0003-018f3c2a-7b1e-7c4d-9a2b-3e5f6a7b8c9d` (46 characters).

## 1. Setup

```xml
<dependency>
    <groupId>com.roconmachine.governance</groupId>
    <artifactId>governance-id-generation</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

```yaml
governance:
  id:
    service-id: "0042"                   # required, exactly 4 characters; keep the quotes
    instance-id-env: INSTANCE_ID         # default
    missing-instance-policy: FAIL_FAST   # or RANDOM (dev/test only)
    uuid-version: V7                     # or V4
    enabled: true
```

The `INSTANCE_ID` environment variable must be **exactly 4 characters**, with no whitespace or `-` (for example `0003`).

> **Docker Swarm:** `{{.Task.Slot}}` alone gives `1`, `2`, ... which fails validation. For slots 1 to 9 you can use `INSTANCE_ID=000{{.Task.Slot}}`.

## 2. How to use it in each case

### 2.1 Plain objects and DTOs (recommended: call the generator)

```java
@Service
public class OrderService {
    private final IdGenerator idGenerator;

    public OrderService(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    public Order createOrder() {
        return new Order(idGenerator.nextIdAsString());
    }
}

public record Order(String id) {}
```

**Pros:** explicit, `final`/records work, easy to test.
**Cons:** you must remember to pass the ID.

### 2.2 Spring beans (`@GenId`)

```java
@Service
public class AuditService {
    @GenId
    private String id;   // set before @PostConstruct

    public String getId() { return id; }
}
```

Works for singleton, lazy, prototype, request and session beans, and `@Bean` results.

**Pros:** no code beyond the annotation.
**Cons:** `null` inside the constructor; a singleton gets only one ID per JVM.

### 2.3 New Spring-managed object each time (prototype)

```java
@Component
@Scope("prototype")
public class Job {
    @GenId
    private String id;
}

@Service
public class JobService {
    private final ObjectProvider<Job> jobs;

    public JobService(ObjectProvider<Job> jobs) { this.jobs = jobs; }

    public Job create() { return jobs.getObject(); }
}
```

**Pros:** new ID per object, with dependency injection.
**Cons:** more ceremony than `new`; `@PreDestroy` is not called.

### 2.4 JPA entities

```java
@Entity
@Table(name = "orders")
@EntityListeners(GovernanceIdEntityListener.class)
public class OrderEntity {
    @Id
    @GenId
    @Column(length = 46)
    private String id;
}
```

```java
OrderEntity saved = repository.save(new OrderEntity());
saved.getId();   // use the returned object
```

**Pros:** automatic on insert.
**Cons:** `null` until persisted; needs the listener on the entity (or in `orm.xml`); long string primary key.

### 2.5 Objects created with `new`, using `@GenId`

```java
public class Ticket {
    @GenId
    private String id;

    public Ticket() {
        GenIdPopulator.populate(this, IdGeneratorHolder::get);
    }
}
```

**Pros:** ID exists right after construction.
**Cons:** depends on static state; a subclass field with an initializer (even `= null`) on its own `@GenId` field overwrites the ID.

### 2.6 Static methods and other non-Spring code

```java
String id = IdGeneratorHolder.get().nextIdAsString();
```

**Pros:** works without injection.
**Cons:** throws `IllegalStateException` before Spring has bound the generator.

### 2.7 Unit tests

```java
IdGenerator generator = new GovernanceIdGenerator(
        new NodeIdentity("0042", "0003"), new UuidV7Source());

IdGeneratorHolder.bind(generator);    // only for code using the holder
try {
    // test
} finally {
    IdGeneratorHolder.unbind(generator);
}
```

### 2.8 Reading an ID

```java
// idParser is an injected IdParser
idParser.serviceId(id);
idParser.instanceId(id);
idParser.creationTime(id);   // empty for V4
```

## 3. Where you can't use `@GenId`

| Case | What happens | Do instead |
|---|---|---|
| `new` without a `populate` call | stays `null` | pass an ID from `IdGenerator` |
| `new` on a `@Component` class | stays `null` | get it from Spring |
| Records | exception if populated | pass the ID to the constructor |
| Non-`String` fields | `GovernanceIdConfigurationException` | use `String` |
| Entity without the listener | stays `null` | add `@EntityListeners` |
| Native or bulk inserts | no callback | set the ID yourself |
| `registerSingleton`, `FactoryBean` products | not processed | set the ID yourself |
| Beans created before the post-processor | not processed | call `IdGenerator` |
| `governance.id.enabled=false` | no IDs; holder throws | keep it enabled |

## 4. Behaviour to watch

- Existing non-blank values are kept, including IDs sent by a client through Jackson. Don't trust request IDs for new records.
- `clone()` copies the ID, and Java deserialization restores it.
- Loading an entity keeps the stored ID.
- Read IDs on proxied beans through a getter.

## 5. Replacing defaults

Declare your own bean of `UuidSource`, `InstanceIdResolver`, `IdParser` or `IdGenerator`.

```java
@Bean
InstanceIdResolver instanceIdResolver() {
    return () -> "0007";
}
```

With Actuator, `/actuator/governanceid` shows the active settings once the endpoint is exposed.

## 6. Which to choose

| You have | Use |
|---|---|
| Plain object, DTO, event | `IdGenerator` (2.1) |
| JPA entity | `@GenId` + listener (2.4) |
| Spring bean | `@GenId` (2.2) |
| No way to inject | `IdGeneratorHolder` (2.6) |

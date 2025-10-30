# テスト環境設定書

**プロジェクト名**: LifeNavi  
**バージョン**: 1.0  
**作成日**: 2025-10-30  
**最終更新日**: 2025-10-30

---

## 目次

1. [テスト戦略](#1-テスト戦略)
2. [テスト環境構成](#2-テスト環境構成)
3. [依存関係設定](#3-依存関係設定)
4. [単体テスト設定](#4-単体テスト設定)
5. [統合テスト設定](#5-統合テスト設定)
6. [DbUnit設定](#6-dbunit設定)
7. [テストデータ管理](#7-テストデータ管理)
8. [テスト実行方法](#8-テスト実行方法)
9. [カバレッジ測定](#9-カバレッジ測定)
10. [ベストプラクティス](#10-ベストプラクティス)

---

## 1. テスト戦略

### 1.1 テストレベル

| テストレベル | 対象 | ツール | カバレッジ目標 |
|--------------|------|--------|----------------|
| 単体テスト | Service層、Utility層 | JUnit 5, Mockito | 80%以上 |
| 統合テスト | API、Repository層 | Spring Boot Test, DbUnit | 70%以上 |
| E2Eテスト | フロントエンド含む全体 | Selenium（将来） | - |

### 1.2 テストピラミッド

```
        /\
       /E2\     少ない（手動または自動化）
      /----\
     / 統合 \    中程度（重要な経路を網羅）
    /------\
   / 単体   \   多い（ロジックを詳細にテスト）
  /________\
```

---

## 2. テスト環境構成

### 2.1 バックエンドテスト環境

```
- Java: 17以上
- Spring Boot: 3.x
- JUnit: 5.9.x
- Mockito: 5.x
- AssertJ: 3.x
- DbUnit: 2.7.x
- H2 Database: テスト用インメモリDB
- TestContainers: MySQL Dockerコンテナ（統合テスト用）
```

### 2.2 フロントエンドテスト環境

```
- Node.js: 18以上
- Jest: 29.x
- React Testing Library: 14.x
- MSW (Mock Service Worker): APIモック用
```

### 2.3 テスト実行環境

```
開発環境:
  - ローカルPC
  - IDE統合（IntelliJ IDEA、VSCode）

CI/CD環境（将来）:
  - GitHub Actions
  - 自動テスト実行
  - カバレッジレポート生成
```

---

## 3. 依存関係設定

### 3.1 pom.xml（Maven）

```xml
<dependencies>
    <!-- Spring Boot Test Starter -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- JUnit 5 (Jupiter) -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- Mockito -->
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-core</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- AssertJ -->
    <dependency>
        <groupId>org.assertj</groupId>
        <artifactId>assertj-core</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- DbUnit -->
    <dependency>
        <groupId>org.dbunit</groupId>
        <artifactId>dbunit</artifactId>
        <version>2.7.3</version>
        <scope>test</scope>
    </dependency>

    <!-- Spring Test DbUnit -->
    <dependency>
        <groupId>com.github.springtestdbunit</groupId>
        <artifactId>spring-test-dbunit</artifactId>
        <version>1.3.0</version>
        <scope>test</scope>
    </dependency>

    <!-- H2 Database (テスト用) -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>test</scope>
    </dependency>

    <!-- TestContainers -->
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>testcontainers</artifactId>
        <version>1.19.0</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>mysql</artifactId>
        <version>1.19.0</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>1.19.0</version>
        <scope>test</scope>
    </dependency>

    <!-- REST Assured (API統合テスト用) -->
    <dependency>
        <groupId>io.rest-assured</groupId>
        <artifactId>rest-assured</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>

<build>
    <plugins>
        <!-- Surefire Plugin (単体テスト実行) -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.0.0</version>
        </plugin>

        <!-- Failsafe Plugin (統合テスト実行) -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-failsafe-plugin</artifactId>
            <version>3.0.0</version>
            <executions>
                <execution>
                    <goals>
                        <goal>integration-test</goal>
                        <goal>verify</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>

        <!-- JaCoCo (カバレッジ測定) -->
        <plugin>
            <groupId>org.jacoco</groupId>
            <artifactId>jacoco-maven-plugin</artifactId>
            <version>0.8.10</version>
            <executions>
                <execution>
                    <goals>
                        <goal>prepare-agent</goal>
                    </goals>
                </execution>
                <execution>
                    <id>report</id>
                    <phase>test</phase>
                    <goals>
                        <goal>report</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

### 3.2 build.gradle（Gradle）

```gradle
dependencies {
    // Spring Boot Test Starter
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
    
    // JUnit 5
    testImplementation 'org.junit.jupiter:junit-jupiter'
    
    // Mockito
    testImplementation 'org.mockito:mockito-core'
    testImplementation 'org.mockito:mockito-junit-jupiter'
    
    // AssertJ
    testImplementation 'org.assertj:assertj-core'
    
    // DbUnit
    testImplementation 'org.dbunit:dbunit:2.7.3'
    testImplementation 'com.github.springtestdbunit:spring-test-dbunit:1.3.0'
    
    // H2 Database
    testImplementation 'com.h2database:h2'
    
    // TestContainers
    testImplementation 'org.testcontainers:testcontainers:1.19.0'
    testImplementation 'org.testcontainers:mysql:1.19.0'
    testImplementation 'org.testcontainers:junit-jupiter:1.19.0'
    
    // REST Assured
    testImplementation 'io.rest-assured:rest-assured'
}

test {
    useJUnitPlatform()
    finalizedBy jacocoTestReport
}

jacocoTestReport {
    dependsOn test
    reports {
        xml.required = true
        html.required = true
    }
}
```

---

## 4. 単体テスト設定

### 4.1 テスト構成

```
src/test/java/
  └── com/lifenavi/
      ├── service/
      │   ├── AuthServiceTest.java
      │   ├── UserServiceTest.java
      │   ├── FoodServiceTest.java
      │   └── ...
      └── util/
          └── CalculatorUtilTest.java
```

### 4.2 基本的なテストクラス構造

```java
package com.lifenavi.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ユーザーサービステスト")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        // テスト前の準備
    }

    @AfterEach
    void tearDown() {
        // テスト後のクリーンアップ
    }

    @Nested
    @DisplayName("プロフィール取得")
    class GetProfileTests {

        @Test
        @DisplayName("正常系: ユーザーIDでプロフィールを取得できる")
        void shouldGetProfileByUserId() {
            // Given
            Long userId = 1L;
            User user = new User();
            user.setId(userId);
            user.setEmail("test@example.com");
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));

            // When
            UserProfileResponse response = userService.getProfile(userId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getEmail()).isEqualTo("test@example.com");
            verify(userRepository, times(1)).findById(userId);
        }

        @Test
        @DisplayName("異常系: 存在しないユーザーIDで例外が発生する")
        void shouldThrowExceptionWhenUserNotFound() {
            // Given
            Long userId = 999L;
            when(userRepository.findById(userId)).thenReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> userService.getProfile(userId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found: " + userId);
        }
    }

    @Nested
    @DisplayName("パスワード変更")
    class ChangePasswordTests {

        @Test
        @DisplayName("正常系: 正しい現在のパスワードで変更できる")
        void shouldChangePasswordWithCorrectCurrentPassword() {
            // テスト実装
        }

        @Test
        @DisplayName("異常系: 間違った現在のパスワードで例外が発生する")
        void shouldThrowExceptionWithWrongCurrentPassword() {
            // テスト実装
        }
    }
}
```

### 4.3 Mockitoの使用パターン

```java
// モックの作成
@Mock
private UserRepository userRepository;

// スタブの設定
when(userRepository.findById(1L)).thenReturn(Optional.of(user));
when(userRepository.save(any(User.class))).thenReturn(user);

// 例外のスタブ
when(userRepository.findById(999L))
    .thenThrow(new ResourceNotFoundException("User not found"));

// 検証
verify(userRepository, times(1)).findById(1L);
verify(userRepository, never()).delete(any(User.class));

// 引数のキャプチャ
ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
verify(userRepository).save(captor.capture());
User savedUser = captor.getValue();
assertThat(savedUser.getEmail()).isEqualTo("test@example.com");
```

---

## 5. 統合テスト設定

### 5.1 テスト構成

```
src/test/java/
  └── com/lifenavi/
      ├── controller/
      │   ├── AuthControllerIT.java
      │   ├── UserControllerIT.java
      │   └── ...
      └── repository/
          ├── UserRepositoryIT.java
          └── ...
```

### 5.2 統合テストの基本構造（H2使用）

```java
package com.lifenavi.controller;

import com.github.springtestdbunit.DbUnitTestExecutionListener;
import com.github.springtestdbunit.annotation.DatabaseSetup;
import com.github.springtestdbunit.annotation.ExpectedDatabase;
import com.github.springtestdbunit.assertion.DatabaseAssertionMode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestExecutionListeners;
import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.support.DirtiesContextTestExecutionListener;
import org.springframework.test.context.transaction.TransactionalTestExecutionListener;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestExecutionListeners({
    DependencyInjectionTestExecutionListener.class,
    DirtiesContextTestExecutionListener.class,
    TransactionalTestExecutionListener.class,
    DbUnitTestExecutionListener.class
})
class UserControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DatabaseSetup("/datasets/users.xml")
    @ExpectedDatabase(
        value = "/datasets/users_after_update.xml",
        assertionMode = DatabaseAssertionMode.NON_STRICT
    )
    void shouldUpdateUserProfile() throws Exception {
        String requestBody = """
            {
                "username": "Updated Name",
                "gender": "MALE",
                "birthDate": "1990-01-01"
            }
            """;

        mockMvc.perform(put("/api/users/profile")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .header("Authorization", "Bearer test-token"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.username").value("Updated Name"));
    }
}
```

### 5.3 TestContainersを使用した統合テスト

```java
package com.lifenavi.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Testcontainers
class UserRepositoryIT {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
        .withDatabaseName("lifenavi_test")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveAndFindUser() {
        // Given
        User user = new User();
        user.setEmail("test@example.com");
        user.setUsername("Test User");

        // When
        User savedUser = userRepository.save(user);

        // Then
        assertThat(savedUser.getId()).isNotNull();
        
        Optional<User> foundUser = userRepository.findById(savedUser.getId());
        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getEmail()).isEqualTo("test@example.com");
    }
}
```

---

## 6. DbUnit設定

### 6.1 DbUnit設定クラス

```java
package com.lifenavi.config;

import com.github.springtestdbunit.bean.DatabaseConfigBean;
import com.github.springtestdbunit.bean.DatabaseDataSourceConnectionFactoryBean;
import org.dbunit.ext.h2.H2DataTypeFactory;
import org.dbunit.ext.mysql.MySqlDataTypeFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class DbUnitConfig {

    @Bean
    public DatabaseConfigBean dbUnitDatabaseConfig() {
        DatabaseConfigBean config = new DatabaseConfigBean();
        config.setDatatypeFactory(new H2DataTypeFactory()); // H2使用時
        // config.setDatatypeFactory(new MySqlDataTypeFactory()); // MySQL使用時
        config.setAllowEmptyFields(true);
        config.setCaseSensitiveTableNames(false);
        return config;
    }

    @Bean
    public DatabaseDataSourceConnectionFactoryBean dbUnitDatabaseConnection(
            DataSource dataSource,
            DatabaseConfigBean dbUnitDatabaseConfig) {
        DatabaseDataSourceConnectionFactoryBean bean = 
            new DatabaseDataSourceConnectionFactoryBean();
        bean.setDataSource(dataSource);
        bean.setDatabaseConfig(dbUnitDatabaseConfig);
        return bean;
    }
}
```

### 6.2 テストデータセットの作成（XML形式）

```xml
<!-- src/test/resources/datasets/users.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<dataset>
    <users 
        id="1"
        email="test@example.com"
        password_hash="$2a$10$..."
        username="Test User"
        gender="MALE"
        birth_date="1990-01-01"
        created_at="2024-01-01 00:00:00"
        updated_at="2024-01-01 00:00:00"
        is_deleted="false"/>
    
    <users 
        id="2"
        email="test2@example.com"
        password_hash="$2a$10$..."
        username="Test User 2"
        gender="FEMALE"
        birth_date="1992-05-15"
        created_at="2024-01-01 00:00:00"
        updated_at="2024-01-01 00:00:00"
        is_deleted="false"/>
    
    <user_profiles
        id="1"
        user_id="1"
        activity_level="1.75"
        activity_level_updated_at="2024-01-01 00:00:00"
        created_at="2024-01-01 00:00:00"
        updated_at="2024-01-01 00:00:00"/>
</dataset>
```

### 6.3 テストデータセットの作成（CSV形式）

```csv
# src/test/resources/datasets/foods.csv
id,user_id,food_name,created_at,updated_at,is_deleted
1,1,"白米",2024-01-01 00:00:00,2024-01-01 00:00:00,false
2,1,"鶏胸肉",2024-01-01 00:00:00,2024-01-01 00:00:00,false
3,1,"ブロッコリー",2024-01-01 00:00:00,2024-01-01 00:00:00,false
```

### 6.4 DbUnitアノテーションの使用

```java
// データベースの初期化
@DatabaseSetup("/datasets/users.xml")

// 複数のデータセット読み込み
@DatabaseSetup({
    "/datasets/users.xml",
    "/datasets/foods.xml",
    "/datasets/meals.xml"
})

// テスト後のデータベース状態の検証
@ExpectedDatabase(
    value = "/datasets/users_after_update.xml",
    assertionMode = DatabaseAssertionMode.NON_STRICT
)

// テスト後のデータベースクリーンアップ
@DatabaseTearDown(
    value = "/datasets/empty.xml",
    type = DatabaseOperation.DELETE_ALL
)
```

---

## 7. テストデータ管理

### 7.1 テストデータディレクトリ構成

```
src/test/resources/
  ├── datasets/
  │   ├── auth/
  │   │   ├── users.xml
  │   │   └── password_resets.xml
  │   ├── nutrition/
  │   │   ├── foods.xml
  │   │   ├── food_details.xml
  │   │   ├── meals.xml
  │   │   └── meal_items.xml
  │   ├── body/
  │   │   ├── body_measurements.xml
  │   │   └── fitness_goals.xml
  │   ├── expense/
  │   │   ├── expense_categories.xml
  │   │   ├── expense_items.xml
  │   │   └── expenses.xml
  │   └── empty.xml
  ├── application-test.properties
  └── schema-test.sql
```

### 7.2 テスト用プロパティファイル

```properties
# src/test/resources/application-test.properties

# H2 Database設定
spring.datasource.url=jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA設定
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect

# ログ設定
logging.level.org.springframework=INFO
logging.level.com.lifenavi=DEBUG
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# テスト用JWT設定
jwt.secret=test-secret-key-for-testing-only
jwt.expiration=3600000
```

### 7.3 テストデータビルダーパターン

```java
package com.lifenavi.testutil;

public class UserBuilder {
    private Long id;
    private String email = "test@example.com";
    private String passwordHash = "$2a$10$...";
    private String username = "Test User";
    private Gender gender = Gender.MALE;
    private LocalDate birthDate = LocalDate.of(1990, 1, 1);

    public static UserBuilder aUser() {
        return new UserBuilder();
    }

    public UserBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public UserBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public UserBuilder withUsername(String username) {
        this.username = username;
        return this;
    }

    public User build() {
        User user = new User();
        user.setId(id);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setUsername(username);
        user.setGender(gender);
        user.setBirthDate(birthDate);
        return user;
    }
}

// 使用例
User user = UserBuilder.aUser()
    .withEmail("custom@example.com")
    .withUsername("Custom User")
    .build();
```

---

## 8. テスト実行方法

### 8.1 Maven

```bash
# 全テスト実行
mvn test

# 単体テストのみ実行
mvn test

# 統合テストのみ実行
mvn verify

# 特定のテストクラス実行
mvn test -Dtest=UserServiceTest

# 特定のテストメソッド実行
mvn test -Dtest=UserServiceTest#shouldGetProfileByUserId

# カバレッジレポート生成
mvn test jacoco:report
```

### 8.2 Gradle

```bash
# 全テスト実行
./gradlew test

# 統合テスト実行
./gradlew integrationTest

# 特定のテストクラス実行
./gradlew test --tests UserServiceTest

# 特定のテストメソッド実行
./gradlew test --tests UserServiceTest.shouldGetProfileByUserId

# カバレッジレポート生成
./gradlew test jacocoTestReport
```

### 8.3 IDE（IntelliJ IDEA）

1. テストクラスを右クリック → Run 'UserServiceTest'
2. テストメソッドの左側の緑アイコンをクリック
3. カバレッジ付き実行: Run 'Tests' with Coverage

---

## 9. カバレッジ測定

### 9.1 JaCoCo設定

カバレッジレポートは以下の場所に生成されます：
- Maven: `target/site/jacoco/index.html`
- Gradle: `build/reports/jacoco/test/html/index.html`

### 9.2 カバレッジ目標

| 層 | カバレッジ目標 |
|----|----------------|
| Service層 | 80%以上 |
| Controller層 | 70%以上 |
| Repository層 | 60%以上（基本的なCRUDのみ） |
| Model層 | 対象外（getter/setterのみ） |

### 9.3 カバレッジ除外設定

```xml
<!-- JaCoCo除外設定 -->
<configuration>
    <excludes>
        <exclude>**/model/**</exclude>
        <exclude>**/dto/**</exclude>
        <exclude>**/config/**</exclude>
        <exclude>**/Application.class</exclude>
    </excludes>
</configuration>
```

---

## 10. ベストプラクティス

### 10.1 テスト命名規則

```java
// ❌ 悪い例
@Test
void test1() { }

// ✅ 良い例
@Test
@DisplayName("正常系: ユーザーIDでプロフィールを取得できる")
void shouldGetProfileByUserId() { }

// ✅ Given-When-Then形式
@Test
void givenValidUserId_whenGetProfile_thenReturnsProfile() { }
```

### 10.2 テスト構造（AAA パターン）

```java
@Test
void shouldCalculateBMI() {
    // Arrange (Given) - テスト準備
    double height = 170.0;
    double weight = 70.0;
    
    // Act (When) - テスト実行
    double bmi = bodyDataService.calculateBMI(height, weight);
    
    // Assert (Then) - 検証
    assertThat(bmi).isEqualTo(24.22, within(0.01));
}
```

### 10.3 テストの独立性

```java
// ❌ 悪い例: テスト間で状態を共有
private User sharedUser; // テスト間で共有される

@Test
void test1() {
    sharedUser = new User();
    sharedUser.setEmail("test@example.com");
}

@Test
void test2() {
    // test1の実行結果に依存してしまう
    assertThat(sharedUser).isNotNull();
}

// ✅ 良い例: 各テストで独立してデータを準備
@Test
void shouldSaveUser() {
    User user = UserBuilder.aUser().build();
    // テスト実行
}

@Test
void shouldFindUser() {
    User user = UserBuilder.aUser().build();
    // テスト実行
}
```

### 10.4 モックの適切な使用

```java
// ✅ 外部依存をモック化
@Mock
private UserRepository userRepository; // DBアクセスをモック

@Mock
private ExternalApiClient externalApiClient; // 外部APIをモック

// ❌ 自分のクラスをモック化しない
@Mock
private UserService userService; // テスト対象をモックにしない
```

### 10.5 テストデータの管理

```java
// ✅ 定数を使用
private static final String TEST_EMAIL = "test@example.com";
private static final String TEST_PASSWORD = "password123";

// ✅ ビルダーパターンを使用
User user = UserBuilder.aUser()
    .withEmail(TEST_EMAIL)
    .build();

// ❌ マジックナンバーを避ける
User user = new User();
user.setId(12345L); // なぜ12345なのか不明
```

### 10.6 例外テスト

```java
// ✅ AssertJを使用した例外テスト
@Test
void shouldThrowExceptionWhenUserNotFound() {
    assertThatThrownBy(() -> userService.getProfile(999L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("User not found: 999");
}

// ✅ JUnit5の assertThrows
@Test
void shouldThrowExceptionWhenInvalidEmail() {
    assertThrows(ValidationException.class, () -> {
        userService.register("invalid-email", "password");
    });
}
```

### 10.7 テストの可読性

```java
// ✅ @Nestedを使用してテストをグループ化
@Nested
@DisplayName("プロフィール更新")
class UpdateProfileTests {
    
    @Nested
    @DisplayName("正常系")
    class SuccessCases {
        @Test
        void shouldUpdateUsername() { }
        
        @Test
        void shouldUpdateGender() { }
    }
    
    @Nested
    @DisplayName("異常系")
    class ErrorCases {
        @Test
        void shouldFailWithInvalidEmail() { }
        
        @Test
        void shouldFailWithDuplicateEmail() { }
    }
}
```

---

## 付録A: テストチェックリスト

### 単体テスト

- [ ] 正常系のテストケースを実装
- [ ] 異常系のテストケースを実装
- [ ] 境界値のテストケースを実装
- [ ] nullチェックのテストケースを実装
- [ ] モックの検証（verify）を実装
- [ ] テストメソッドに日本語の説明を追加（@DisplayName）
- [ ] Given-When-Thenの構造を守る

### 統合テスト

- [ ] APIエンドポイントのテストを実装
- [ ] データベーストランザクションのテストを実装
- [ ] テストデータ（XML/CSV）を準備
- [ ] @DatabaseSetupでデータを投入
- [ ] @ExpectedDatabaseで結果を検証
- [ ] 認証が必要なエンドポイントのテスト

### カバレッジ

- [ ] Service層のカバレッジが80%以上
- [ ] Controller層のカバレッジが70%以上
- [ ] JaCoCoレポートを確認
- [ ] 重要なビジネスロジックが100%カバーされている

---

**文書バージョン**: 1.0  
**最終更新日**: 2025-10-30  
**作成者**: Claude (Anthropic)

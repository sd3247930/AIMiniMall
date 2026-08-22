---
name: unit-testing
description: 为项目核心代码创建单元测试并执行，生成测试报告。覆盖后端（Java 17 + Spring Boot，JUnit 5 + Maven）与前端（Vue 3，Node 内置 test runner）两层：扫描核心函数、编写测试用例、运行测试、汇总通过率/失败详情并输出 Markdown 报告。当用户说“单元测试”“创建测试”“跑测试”“执行测试”“测试报告”“测试一下”时使用。
---

# 单元测试

## 工作流程

1. 扫描核心模块，区分两层：
   - **后端 Java 模块**（如 `backend/src/main/java/com/minimall/service/` 下的 MemberService、OrderService、CartService）：JUnit 5 直接可测，测试放 `backend/src/test/java/com/minimall/`。
   - **前端 JS 模块**（如 `frontend/src/utils/`、`frontend/src/stores/`）：优先使用 Node 内置 test runner（node:test），测试文件与源码同目录（`*.test.js`）；如需 Vue 组件测试再引入 Vitest。
2. 创建测试文件：
   - 后端：运行 `cd backend && mvn -q test`。
     - 纯逻辑服务（会员等级、折扣计算）直接 `new` 实例测试，不启动 Spring 容器。
     - 需要数据库的服务测试用 Spring Boot Test + H2 内存库（`@SpringBootTest` + `@AutoConfigureTestDatabase`），禁止触碰真实 MySQL 数据。
   - 前端：运行 `cd frontend && npm test`（对应 `node --test`，自动发现 `*.test.js`）。
     - 优先测纯函数（金额格式化、会员等级文案、折扣工具），用 node:test 零依赖即可。
3. 每个函数至少覆盖：正常输入、边界值（0、阈值临界点、最大值）、异常输入（非法值、不存在 ID）。
4. 每个用例加中文注释说明意图。
5. 执行测试：
   - 后端：`cd backend && mvn -q test`
   - 前端：`cd frontend && npm test`
   - 需要覆盖率时：后端可选接入 jacoco；前端 `node --test --experimental-test-coverage`。
6. 生成报告：汇总用例总数、通过数、失败数、成功率；失败用例列出“类/方法/输入/期望值/实际值”；写入项目根目录 `test-report.md`（中文、表格）。
7. 处理失败：定位是代码 bug 还是测试断言错误，修复后重跑直到全部通过；向用户解释失败原因。

## 测试模板（后端 Java）

```java
package com.minimall;

import com.minimall.service.MemberService;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

// 会员等级计算测试
class MemberServiceTest {
    @Test
    // 用例：累计消费 0 元 → 普通会员，等级 0
    void 普通会员无折扣() {
        MemberService service = new MemberService();
        assertEquals(0, service.resolveLevel(BigDecimal.ZERO));
    }
}
```

## 测试模板（前端 node:test）

```js
import { test } from 'node:test'
import assert from 'node:assert/strict'
import { memberLevelText } from './member.js'

// 用例：会员等级文案映射
test('心悦2级 显示“心悦2级”', () => {
  assert.equal(memberLevelText(2), '心悦2级')
})
```

## 注意事项

- 只验证行为，不改动被测代码逻辑；测试发现 bug 时向用户报告后修复。
- 数据库相关测试一律使用 H2 内存库（测试环境），禁止污染真实 MySQL 数据库。
- 测试命令必须能从项目根目录运行：后端 `mvn -f backend/pom.xml test` 或进入 backend；前端 `npm --prefix frontend test` 或进入 frontend。
- 报告全程中文，失败信息包含可操作的修复建议。

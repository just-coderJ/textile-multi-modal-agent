# 记录
1. @Target({ElementType.METHOD, ElementType.TYPE}): 表示这个注解**可以写在类上，也可以写在方法上**
2. @Retention(RetentionPolicy.RUNTIME): 运行时保留注解信息。**只有 RUNTIME，AOP 切面才能在程序运行时读取到这个注解**
3. @Documented: javadoc 生成文档时会带上这个注解描述
4. @Component：交给 Spring 管理，成为 Bean
5. @Aspect：标记这是 AOP 切面类
6. @Before("@annotation(requiresPermissions)")：在@annotation(requiresPermissions)注解前执行
7. @RestControllerAdvice：统一捕获整个 SpringBoot 项目 Controller 抛出的异常
8. @ExceptionHandler：指定捕获哪一类异常，然后自定义处理逻辑，搭配 @RestControllerAdvice 就是全局异常捕获，不用到处写 try-catch
9. McpToolProvider可能不存在，使用ObjectProvider允许Bean不存在
10. 在接口中为方法添加其default方法有利于减少后续实现类的冗余代码
11. SSE：是一种用于从服务器到客户端的 单向、实时 数据传输技术，基于 HTTP协议实现。
```java
// @GetMapping value = "/chat/gen/code", produces = MediaType.TEXT_EVENT_STREAM_VALUE
// produces = MediaType.TEXT_EVENT_STREAM_VALUE：声明接口返回的数据类型为 text/event-stream（SSE 协议的标准媒体类型），告诉浏览器：这是一个流式响应，需要保持连接并持续接收数据，而非一次性响应。
// 如果只返回 Flux<String>, 前端 EventSource 无法解析，会认为是无效数据。如果返回单个 ServerSentEvent,只能推送一次数据，无法实现 “持续流式输出”。 Flux<ServerSentEvent<String>>  能同时满足：“持续发射数据”（Flux 的能力） 和 “数据符合 SSE 协议”（ServerSentEvent 的作用），从而实现前端实时接收流式数据的需求。
// 前端代码通过 EventSource 与后端 SSE 接口建立连接，通过 onmessage 实时接收并解析后端推送的代码片段（与后端 d 键对应），通过 done 事件监听生成完成信号
```
13. Flux：Java 响应式编程库（如 Project Reactor）中的核心类，专门用于处理异步、流式的数据序列。
14. AtomicBoolean: 多线程下，线程安全的布尔标记变量。
15. Jackson: Jackson中的ObjectMapper可以将文件、字符串或流解析JSON。将JSON解析为Java对象也称为从JSON反序列化Java对象。ObjectMapper可以把JSON解析为用户自定义类对象, 或者解析为JSON内置的树模型的对象如readTree()方法。
16. ObjectMapper.writeValueAsString
17. Flux.from Flux.error
17. 语音识别：PcmWavRecorder


## 身份验证
springSecurity提供了一套全面的安全解决方案，包括身份验证、授权、防止攻击等功能。

## 业务模块

### 综合问答业务
> 如何支持图片、语音、文件上传的？

1.判断用户传递类型（文本/图片/语音/文件）
文本:chatStream
图片：multiModelChat
语音：AsrController.asr
文件：multiModelChat

2.记录用户和token用量
3.格式化最终格式，将对话转为sse格式

### 智能报价

1.解析参数，判断邮件最终需要什么语言
2.生成prompt，调用chat方法获取最后的String

### 竞品调研

1.判断是否有对应mcp调用功能，有则发送给agent，格式化返回格式

### 合规校验

1.通过 documentParseService.parse 判断文件类型分别处理 （pdf、md/txt）
pdf: 通过PDDocument解析pdf文件，PDFTextStripper.getText获取文件内的文本内容
md/txt: 使用`StandardCharsets.UTF_8` 将bytes返回对应的utf_8类型
2.定义对应的Rule和RiskRule规则
3.将pdf文本传给agent
4.reflect初稿，观察是否有偏差
5.返回report格式

### 面料识别

1.通过fabricService.detect获取结果，入参是bytes，contentType
2.门禁判定，用于判断是否上传对应的图片（callVision调用模型获取结果，返回对应的JSON格式，JSON格式主要是标识位和原因）
3.疵点检测，用于检测图片中的疵点（callVision调用模型获取结果，返回对应的JSON格式，JSON格式主要是给出具体的等级、疵点位置、评定语等）
优化点：可以将JSON格式换成对应的类，提升代码可读性和维护性。


![img.png](note/img.png)



# 重构
## 流程
1. AI大模型接入（JDK需要在17以上，推荐17或者21）
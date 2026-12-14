

## 系统架构



``` lua
campus
├── campus-common -- 工具类及通用代码模块
├── campus-mbg -- MyBatisGenerator生成的数据库操作代码模块
├── gateway -- 基于Spring Cloud Gateway的微服务API网关服务
├── campus-feign -- campus feign客户端
├── campus-admin -- 后台管理系统服务
├── campus-search -- 基于Elasticsearch的文章搜索系统服务
├── campus-portal -- 微信小程序端系统服务
├── campus-file -- 上传、删除文件服务
├── campus-mq-consumer -- 处理消息的模块
└── campus-mq-publisher -- 往消息队列存储消息的模块
```



## 开发日志

- [x] redis中如何做到数据同步（比如user的信息，如果在redis中修改了user信息，那么其他地方存储的数据要级联修改吗）

  提出时间 23/1/12 

  无法做到同步，修改取user信息的时机

- [x] 通信模块的开发（基于websocket与消息队列的通信模块 ）

  提出时间 23/1/10 问题状态：解决

- [x] 已开发模块的测试

  问题状态：测试中  

  已测试模块：用户登录获取token、从redis中获取缓存信息、从数据库或redis中请求文章信息、评论文章并存入redis

  已测试时间  23/1/29

- [ ] 给项目增加完善的日志系统

  提出时间 23/1/12 问题状态：待解决

- [x] 重新学习Rabbitmq (之前没有实践经验)完善项目功能（用消息队列进行通信功能、秒杀积分券功能）

  提出时间：23/1/12 开始时间：23/1/12 结束时间：23/1/15

- [x] 完成文章界面，达到最终效果

  提出时间：23/1/15 结束时间：23/1/16

- [x] 泛型的使用

  提出时间：23/1/15 
  
- [x] 构建rabbitmq模板，完成异步操作redis以及mysql功能

  提出时间：23/1/16 

  23/1/16 完成 消息的推送

  23/1/17完成消息接收以及数据的处理
  
- [x] 网关拦截所有合法请求，过滤器出现bug

  提出时间：23/1/30

  完成时间：23/1/31
  
- [x] 点赞功能未实现。

  提出时间：2023/2/3

  完成时间：23/2/10

- [x] 上传图片controller未实现

  提出时间：2023/2/3

  完成时间：23/2/7

- [x] websocket部分还没有接触，聊天模板还没有开始做

  提出时间：2023/2/3

- [x] ElasticSearch部分还没有开始做，

  提出时间：2023/2/3

- [x] 热点文章还未实现

  提出时间：2023/2/3
  
- [x] 重新设计redis中动态存储的信息，用户信息不能及时更新，或者想办法让动态中用户信息可以实时更新

  也是第一个待解决/待发现的问题

  提出时间：23/2/9 
  
  解决方案：直接每次重新获取
  
- [x] 每次新增动态后返回页面无法自动刷新当前界面

  提出时间：23/2/10

  解决时间：23/2/11

- [x] 关于用户点赞列表，如果动态删除了，已经点赞的文章如何处理？

  提出时间：23/2/11

## 开发时所遇到的问题(后端)

### 1、在使用Maven管理项目时，子模块无法调用父模块中统一定义的依赖版本号

在父模块的POM文件中，<properties>里定义版本号；

<dependencies>里写父模块的依赖，这里面的依赖都是直接继承给子模块的；

<dependencyManagement>里写由父模块统一管理的依赖，只写版本号，不在这里面写依赖信息，子模块是无法使用<properties>中统一管理的版本号的，<dependencyManagement>里的依赖不会直接继承给子模块，而是需要由子模块显式调用。(二次踩坑，<dependencyManagement>里依赖必须指定版本号)

另外，需要在父模块中<model>里写子模块的名称，在子模块<parent>中写父模块的信息，完成绑定后才可以统一管理依赖版本号。

### 2、在使用**hutool**的**JSONUtil**时，把一个**json**字符串转换成一个bean时，时候可以忽略bean中不存在的属性

JSONUtil.toBean()自动忽略不存在的属性

### 3、在子模块中使用单元测试，启动时报错 *Error creating bean with name 'configurationPropertiesBeans'* 

起初以为时springcloud版本与springboot版本不适配 检查了配置发现使用的是2.7.7的springbooot以及2021.0.1的springcloud，版本是适配的。

1）还是不行后来降低了版本成功运行。

2）把springcloud依赖写在<dependencies>里成功使用 ，暂时先使用第二种解决方案

![](images/branch-2022.png)

![](images/branch-2021.png)

![](images/branch-2.2.x.png)

版本修改一致之后记得把@SpringBootTest给注释了，因为项目还没有搭建成功，springboot还无法成功运行，测试普通方法不使用spring容器直接注释掉即可。

### 4、token以及用户信息存储方式

1、token:存储用户信息 这样可以省一个redis中的键，同时节省了redis占用的内存 缺点 token有失效时间 每次用户使用小程序都需要重新从数据库获取数据

2、token：存储openid 然后reids中user:openid 存储用户展示用的数据 不设置过期时间 每次修改信息都更改此数据

3、redis中存token仅仅用于判断身份合法性，因为每次验证token都要去获取用户的信息，验证成功后把token存入ThreadLocal中 。

因为现在还没测试微服务网关调用其他模块是否可以共享ThreadLocal，所以暂时采用方案二，方案三是方案二的优化版，后续controller需要用户的信息时不必再向redis发送请求。



### 5、全局异常处理的设计

首先在campus-common模块定义了BaseException(异常基类)，每个模块想要自定义异常就继承这个类，然后再写一个ExceptionHandler去做统一异常处理。

如果在ExceptionHandler中同时定义了Exception和RuntimeException，当遇到RuntimeException时，会优先调用定义捕获RuntimeException的方法。



### 6、文章表、评论表、动态表的设计

关于评论表，设计时遇到瓶颈，因为要考虑子级评论的问题，所以要思考怎么去存储能效率最高。

1、SQL语句查询评论表时，把所有的子级评论都查出来放在一个实体类中

2、SQL只根据文章、动态id去查询，分级这块交给java程序去做

3、SQL只简单把评论查出来，分级交给前端去做



学习了github上优质项目的数据库设计  文章表内容字段使用`mediumtext`，摘要使用`text`而不是`varcher`  

> TINYINT:大小（1byte）,范围（有符号为-128到127，无符号为0到255），用于小整数值，对应于java中的Byte类型；
>
> SMALLINT:大小（2byte），范围（有符号为-32768到32767，无符号为0到65535），用于大整数值，对应于java中的Short类型；
>
> MEDIUMINT:大小（3byte），范围（有符号为-8388608到8388607，无符号为0到65535），用于大整数值，对应于java中的Integer类型
>
> INT或INTEGER:大小（4byte），范围（有符号为-2147483648到2147483647，无符号为0到4294967295），用于大整数值，也对应于java中的Integer类型
>
> BIGINT:大小（8字节），范围（有符号为-9223372036854775808到9223372036854775807，无符号为0到18446744073709551615），用于极大整数值，对应于java中的Long类型
>
> FLOAT:大小（4字节），范围（有符号为-3.402 823 466 E 38到-1.175 494 351  E-38)，0，(1.175 494 351 E-38到3.402 823 466 351 E  38，无符号为0~18446744073709551615），用于单精度浮点值，对应于java中的Float类型
>
> DOUBLE:大小（8字节），范围（(-1.797 693 134 862 315 7 E 308 到-2.225 073 858  507 201 4 E-308)，0，(2.225 073 858 507 201 4 E-308 到 1.797 693 134 862  315 7 E 308)），用于双精度浮点值，对应于java中的Double类型；
>
> DECIMAL:大小（对DECIMAL(M,D) ，如果M>D，为M 2否则为D 2），范围（依赖于M和D的值），用于小数值，尤其用于金融相关，对应于java中的Long类型；
>
> #### mybatis生成时都对应到java中的Date类型
>
> DATE:大小（3byte），范围（1000-01-01到9999-12-31），格式（YYYY-MM-DD），用于日期值；
>
> TIME:大小（3byte），范围（-838:59:59到838:59:59），格式（HH:MM:SS），用于连续时间；
>
> TIMESTAMP:大小（4byte），范围（1970-01-01 00:00:00/2038，结束时间是第 2147483647  秒，北京时间 2038-1-19 11:14:07，格林尼治时间 2038年1月19日 凌晨 03:14:07），格式（YYYY-MM-DD  HH:MM:SS），用于混合日期和时间值
>
> DATETIME:大小（8byte），范围（1000-01-01 00:00:00到9999-12-31 23:59:59），格式（YYYY-MM-DD HH:MM:SS），也用于混合日期 时间值
>
> CHAR(n):大小（0~255 byte，注意定义时指定的n为字符数，而不是字节数），用于定长字符串；
>
> VARCHAR(n):大小（0~65535 byte，n也是指的字符数），用于变长字符串；
>
> TINYBLOB:大小（0~255 byte），用于不超过 255 个字符的二进制字符串；
>
> BLOB:大小（0~65535 bytes），用于二进制形式的长文本数据；
>
> MEDIUMBLOB:大小（0~16777215 bytes），用于二进制形式的中等长度文本数据；
>
> LONGBLOB:大小（0~4294967295 bytes），用于二进制形式的极大文本数据；
>
> TINYTEXT:大小（0~255 bytes），用于短文本字符串；
>
> TEXT:大小（0-65 535 bytes），用于长文本数据
>
> MEDIUMTEXT:大小（0~16777215 bytes），用于中等长度文本字数据；
>
> LONGTEXT:（0~4294967295 bytes），用于极大文本数据（足够足够大了，再长的文本数据也基本上够你用了）；
>
> 对了，还有一个BIT布尔类型，对应于java中的Boolean类型

以上时mysql中常用的字段数据类型



### 6、首次启动项目（完成小程序端部分接口后进行测试）报错 `org.yaml.snakeyaml.error.YAMLException:java.nio.charset.MalformedInputException: Input length = 1`

已解决：maven编译配置文件的时候默认是GBK,要修改为UTF-8 

直接在父工程的pom.xml文件中加入：（<properties>标签中还有其他jar包版本号）

```xml
<properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
        <maven.compiler.encoding>UTF-8</maven.compiler.encoding>
        <java.version>1.8</java.version>
        <spring.cloud.alibaba.version>2021.0.1.0</spring.cloud.alibaba.version>
    </properties>
```

错误的解决方案：控制台保存原因是maven编译编码问题，改idea的FileEncoding文件编码是没有用的



### 7、服务成功启动、nacos成功启动，但是无法在nacos首页里查看到服务

由于是第一次写cloud项目所以有点不熟悉而犯下了这个低端错误---没有引进web依赖包

```xml
 <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
</dependency>
```



### 8、（巨坑）微服务、网关(gateway)在nacos上成功注册，但是使用gateway去调用微服务老是报503的错

首先检查无数遍配置没有问题

```yml
gateway:
  routes:
    - id: campus-portal # 路由标示，必须唯一
      uri: lb://campusportal # 路由的目标地址
      predicates: # 路由断言，判断请求是否符合规则
        - Path=/portal/**
```

百度了好多提供的解决方案也无法解决 直到找到一个依赖的问题：

nacos兼容feign，feign集成ribbon，默认实现负载均衡；或许是nacos不兼容springcloud gateway自带的ribbon。

引入springcloud的负载均衡依赖，问题解决（二选一即可）

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-loadbalancer</artifactId>
</dependency>
```

```xml
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-starter-openfeign</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.cloud</groupId>
        <artifactId>spring-cloud-loadbalancer</artifactId>
    </dependency>
```


### 9、gateway设置请求白名单，放行无需登录的接口

在gateway的application.yml中配置白名单uri

使用若依后台的StringUtils中的matches方法去判断请求的url是否属于白名单中的url(满足正则，不能简单使用contain方法)

### 10、代码生成器Exemple类使用方法

```java
CampKindExample find=new CampKindExample();
CampKindExample.Criteria criteria = find.createCriteria();
criteria.andIdIsNotNull();
List<CampKind> campKinds = kindMapper.selectByExample(find);
```

如果要使用delete就调用MBG生成的mapper中的deleteByExample方法，十分方便

### 11、在控制台查看sql语句

yml文件中配置：

```yml
logging:
  level:
    com.copyctrl.portal: debug
    com.copyctrl.mapper: debug
  pattern:
    dateformat: MM-dd HH:mm:ss:SSS
```

### 12、使用mbg生成的mapper中所有insert语句会把create_time、update_time也带上（TIMESTAMP类型的数据），现在想不带这两个数据，需要如何操作

不好解决 手动修改mapper.xml 或者进行插入操作时传入一下new Date() 选择了后者，因为表多，不可能每个表都去修改mbg生成的mapper

### 13、使用java8新特性stream流操作把一个List<String>转换成List<CampKind>

```java
List<CampKind> campKinds = stringRedisTemplate.opsForList().range(RedisConstant.PASSAGE_TYPE, 0, -1)
        .stream()
        .map(json -> JSONUtil.toBean(json,CampKind.class))
        .collect(Collectors.toList());
```

### 14、新增操作时异步把数据存入redis中

使用springboot的@EnableAsync进行异步操作

自定义线程池：

```java
@Configuration
@Slf4j
public class ThreadPoolConfiguration {
    @Bean(name = "defaultThreadPoolExecutor", destroyMethod = "shutdown")
    public ThreadPoolExecutor systemCheckPoolExecutorService() {

        return new ThreadPoolExecutor(3, 10, 60, TimeUnit.SECONDS,
                new LinkedBlockingQueue<Runnable>(10000),
                new ThreadFactoryBuilder().setNameFormat("default-executor-%d").build(),
                (r, executor) -> log.error("system pool is full! "));
    }

}
```

在异步处理的方法上添加注解 `@Async` ，当对 `execute 方法` 调用时，通过自定义的线程池 `defaultThreadPoolExecutor` 异步化执行  `execute 方法`

### 15、消息队列的设计

创建消费者以及生产者模块，因为此项目是消费者优先启动，所以在消费者模块配置mq队列、交换机信息。

消息队列在此项目负责的任务：（暂定）

1、模块间的异步通信

2、模块内的异步存储（已完成）

使用消息队列异步操作数据库中的数据，使用场景（举例）：删除评论时用户操作后仅需要从redis把评论删除，从redis成功删除评论后，返回用户成功操作标识，并且把删除任务插入消息队列中，由消费者监听依次完成删除mysql中的数据操作，完成数据同步。

3、用于秒杀积分券

### 16、PageHelper的使用

完善文章功能时想起查询文章时应该做分页操作，而不是直接去把所有文章检索出来，由于使用的时mbg生产的mapper，不提供分页的sql语句，所以要使用第三方工具PageHelper去完成分页操作

第一步 添加依赖：

```xml
<dependency>
    <groupId>com.github.pagehelper</groupId>
    <artifactId>pagehelper-spring-boot-starter</artifactId>
    <version>1.3.0</version>
</dependency>
```

第二步 在yml中新增配置：

```yml
pagehelper:
  helper-dialect: mysql
  reasonable: true
  support-methods-arguments: true
```

第三步 查询操作之前先设置分页信息

```java
PageHelper.offsetPage(page,10);//第一个参数是页码，第二个参数是查询数量
```

### 17、Redis中评论缓存设计

原计划使用的是list去存储，cache:comment:文章id 作为key，每个文章的json字符串作为value，但是后来想进行删除操作时，没有相应的api去很好的从redis中删除，暂时改为hash，key值不变，评论的id作为filed值，json作为value值。关于评论排序，写一个工具类去划分子级评论。

### 18、消息队列消费者如何处理redis/mysql数据

原计划redis、mysql中每种数据类型的增删改查都写好对应的方法，传过去直接调用对应的方法，方法名用枚举类规范好，但是这样感觉太呆了，后来采用反射机制，先写mysql，mysql传递的实体类仅仅需要把方法名、方法参数、执行方法的mapper类传进入。消费者处理时只需要利用反射机制输入各种参数即可，调用invoke方法执行，这种思路待测试。



### 19、springboot中使用@ComponentScan遇到的问题

默认值时当前包，如果引入其他包后给他赋值，会导致当前项目的controller404

### 20、在switch的不同case中定义同一个变量会报错

```java
switch (channel) {
            case "A":
                ABC abc = new ABC("A");
                break;
            case "B":
                ABC abc = new ABC("B");
                break;
            default:
                return; 
}
```
在括号"{}"中定义的对象，作用域在这对括号里面。在上面的代码样例中，abc的作用域在整个switch语句中，不只是在具体的某个case语句中，所以重复定义相同变量，会导致报错。

```java
switch (channel) {
            case "A": {
                ABC abc = new ABC("A");
            }
                break;
            case "B": {
                ABC abc = new ABC("B");
            }
                break;
            default:
                return; 
}
```

### 21、消息队列消费者模块工具类使用注解注入mapper为null

要使用@Commpent注册工具类，使用工具类时要使用注解@Autowrited。spring容器三级缓存可以解决。

### 22、使用反射机制调用ListOperations中的rightPushAll方法，抛出异常NoSuchMethodException

详细报错原因：

`Caused by: java.lang.NoSuchMethodException:org.springframework.data.redis.core.DefaultListOperations.rightPushAll(java.util.ArrayList)`

看了源码了解了首先是缺少了一个参数，修改之后依旧报错：

```java
ListOperations<String, String> ops = stringRedisTemplate.opsForList();
ops.getClass()
.getMethod(redisData.getMethodName(),Object.class,Collection.class)
.invoke(ops,redisData.getKey(),redisData.getDataList());
```

[^上边是消息队列处理redis数据撰写的部分代码]: 使用反射机制

新报错：

```java
java.lang.IllegalAccessException: 
class com.copyctrl.consumer.utils.RedisUtil cannot access a member of class org.springframework.data.redis.core.DefaultListOperations with modifiers "public"
```

解决方案：（后期再查询资料为何public方法也需要授权）

```java
Method method = ops.getClass().getMethod(redisData.getMethodName(), Object.class, Collection.class);
method.setAccessible(true);
```

新报错：

```java
Caused by: java.lang.ClassCastException: class cn.hutool.json.JSONObject cannot be cast to class java.lang.String (cn.hutool.json.JSONObject is in unnamed module of loader 'app'; java.lang.String is in module java.base of loader 'bootstrap')
```

解决方案：（存入消息队列时先把对象转换成json字符串）

```java
List<String> collect = campKinds.stream().map(campKind -> JSONUtil.toJsonStr(campKind)).collect(Collectors.toList());
```

### 23、从mysql查数据时  TEXT数据类型映射到java中String数据类型接收数据为null

经过多次试验及查找相关资料，使用selectByExampleWithBLOBs替换selectByExample来进行查询，则可以成功获取到值

    分析：
    检索的字段中包含大字段类型时，必须用selectByExampleWithBLOBs，不检索大字段时，用selectByExample就足够了。update同样如此。

### 24、网关拦截所有合法请求，过滤器出现bug

这里是前期设计出了问题，经过token刷新过滤器之后把用户的openid存入headers，但是在验证合法请求的过滤器时没有从header中取数据导致每次都判断为空，拦截请求。

### 25、mybatis insert语句返回插入数据后的id

```xml
  <insert id="insert" parameterType="com.copyctrl.model.CampDynamic" useGeneratedKeys="true" keyProperty="id">
    <selectKey keyProperty="id" order="AFTER" resultType="java.lang.Integer">
      SELECT LAST_INSERT_ID()
    </selectKey>
    insert into camp_dynamic (user_id, pic, liked,
      create_time, update_time, body
      )
    values (#{userId,jdbcType=INTEGER}, #{pic,jdbcType=VARCHAR}, #{liked,jdbcType=INTEGER},
      #{createTime,jdbcType=TIMESTAMP}, #{updateTime,jdbcType=TIMESTAMP}, #{body,jdbcType=LONGVARCHAR}
      )
  </insert>
```

useGeneratedKeys="true" keyProperty="id"

直接调用实体类的get方法即可取出id

### 26、“朋友圈”的设计

 获取关注好友的动态 用stream流进行按时间排序，如果想分页查询，就必须给每个用户开通一个“收件箱” （feed流的拉模式）用于监听关注的人发布的动态，采用”收件箱“就要在发布动态时做工作，会占用一定的内存。 如果不使用邮箱的话，每次点开“朋友圈”就会一次性加载出所有好友动态，数据多了会影响用户的体验

如果采用收件箱，为了在一定程度上减少内存消耗，采用list数据类型最为合适，list里存放好友的动态id，只能接收关注后用户发布的消息，（或者每次关注好友都给收件箱进行重排，考虑性能消耗暂时只考虑第一种），如果想看好友历史动态，可以点击好友主页进行查看。

好友每发布一个动态，程序就把动态发布成功后的id插入到关注用户的收件箱里。

删除动态时不去主动操作list队列，每次小程序拉取那一页的动态时，从redis中找不到数据，随时把那个id值从收件箱中擦除。（当然使用异步-多线程或者消息队列）

目前来看 采用feed流的拉模式较为合理。

所有动态评论都单独从redis中取，不再一并转发给小程序端，小程序端想看某个动态时，在进行查询

升级：采用sortedset替代list，用于分页查询，新增动态后，从redis中取出粉丝列表，在进行后续操作。  

### 27、查询文章时从数据库取数据逻辑修改

```java
if (scrollResult.getList()==null||scrollResult.getList().size()==0){
    //如果从redis中没有查询到数据，就从mysql中查
    PageHelper.offsetPage(0,10);
    CampPassageExample some = new CampPassageExample();
    CampPassageExample.Criteria criteria = some.createCriteria().andCreateTimeLessThan(new Timestamp(max));
    criteria.andKindEqualTo(kind);
    some.setOrderByClause("create_time");
    List<CampPassage> campPassages = passageMapper.selectByExample(some);
    //如果mysql中可以查到数据，就同步到redis  使用消息队列
    if(campPassages.size()>0){
        List<PassageDTO> passageDTOS = BeanUtil.copyToList(campPassages, PassageDTO.class);
        Map dataMap=new HashMap();
        for (PassageDTO passageDTO : passageDTOS) {
            dataMap.put(passageDTO.getCreateTime().getTime()+passageDTO.getId(),JSONUtil.toJsonStr(passageDTO));
        }
        RedisData data = RedisData.getRedisDataMap(RedisKind.SORTEDSET, dataMap, "add", RedisConstant.PASSAGE_KIND+kind);
        data.setUseFor(true);
        SendData send=new SendData();
        send.setRedisData(data);
        send.setDataType(true);
        dataPublisher.redisData(JSONUtil.toJsonStr(send));
    }
}
```

这部分代码逻辑是查询文章时，如果查不到文章，那么从数据库去查这个时间戳一下的，这个意义其实不大，应该在管理后台去手动同步文章（redis出错的情况下），暂时保留代码。



### 28、controller返回的时间总是和redis/mysql中的相差8个小时，且时间的格式对不上

由于返回值content-type类型为application/json格式的数据，默认使用jackson来进行json序列化，所以只需要对jackson的属性进行设置即可，在配置文件中添加如下配置：

```yml
spring:
  jackson:
    time-zone: GMT+8
    date-format: yyyy-MM-dd HH:mm:ss          
```

### 29、 List数组使用stream根据时间进行排序实现

```java
List<CommentDTO> comments = commentService.findByTextId(id,type)
        .stream()
        .sorted(Comparator.comparing(CommentDTO::getCreateTime).reversed())
        .collect(Collectors.toList());
```

### 30、图片上传功能的设计

考虑到前端上传图片和保存用户信息、发布动态、文章等功能是异步执行的，如果上传完图片用户没有进行后续操作，那么会造成储存空间的浪费，所以要把这些没有用到的图片删除掉。

在此项目中用延迟队列去解决。每次上传过照片，就把回显的图片名称放入一个删除队列，设置10分钟的TTL（类似redis中key的存活时间），等时间过期时，消费队列自动去取出文件名，然后用File的api进行删除，或者直接设置30分钟的时长，防止用户编辑长文章- -

### 31、requestParam与requestBody的区别（基本）

RequestParam注解接收的参数是来自于requestHeader中，即请求头，也就是在url中，格式为xxx?username=123&password=456，

RequestBody注解接收的参数则是来自于requestBody中，即请求体中。

### 32、在使用restful接口进行请求时（动态发布接口），报错：java.net.URISyntaxExceptionIllegal: character in path at index 235

百度了解可能是因为发送的json数据中包含非法字符（空格、回车）去掉文本中的空格回车依旧报错

### 33、数组的stream流操作

问题场景：mysql中存储的pic是字符串，前端使用的是数组解析图片（动态可以含多个图片）

```java
//先把字符穿的[]去掉并且以,划分数组元素获得图片路径数组
String[] pics = StrUtil.removeAll(pic, '[', ']').split(",");
//数组使用stream流需要调用方法
pics = pics.length==0?null:Arrays.stream(pics)
    .map(p -> p.replace("\"", ""))
    //String[]::new不加这个参数返回的是object数组对象
    .toArray(String[]::new);
```

### 34、点赞功能的设计

每个用户在redis中存储一个list或者set集合，用来存放已点赞的动态id，取文章时，用stream流来判断是否已经点赞，给dynamic增加一个新的属性liked。

点赞的list/set集合不必另行设置，用户第一次点赞时往里存数据，没有点赞就是一个空集合。

点赞要做的操作：

1、往redis中用户点赞列表添加id

2、更改redis中动态info点赞数

3、消息队列去异步操作数据库中点赞数

取消赞同步骤

### 35、关于完成给动态点赞功能时遇见的坑

设计点赞功能耗费了我两个小时的工作量，原以为按以上的逻辑一二十分钟就可以解决，下面记录一下我踩到的坑。

第一次coding：点赞功能完成，微信小程序端点赞，传来一个动态id，后端程序从redis中取出用户id，完成一次点赞，从redis中取出动态的数据，异步修改redis中点赞量、mysql中的点赞量。一切测试完毕，第一次coding时还在追求前端的完美，前端加了函数，点赞成功、失败时都去调用获取当前文章点赞数量，重新渲染到页面，因为考虑到可能多个用户同时点赞，不能单纯操作静态数据。后来返回的数据总是点赞之前的，后来想想可能是做了异步，修改操作有延迟，所以就翻车了，暂时放弃了这个动态获取点赞数的功能，而是每次重新获取数据，获取最新的点赞量，这个小插曲就跳过了，但是后边越测试越不对，本来没有图片的动态，赞点着点着有图片了，后来甚至500（超出mysql字符限制）经过debug发现，由于操作数据库使用的类是CampDynamic（后边简称类1），而redis中存放的映射类是DynamicDTO（后边简称类2）。之所以这样设计，因为mysql中没有数组数据类型，而动态的图片是可以上传多个的，所以类1的pic是string数据类型，而类2的pic是数组数据类型。这就导致，调用BeanUtil.copyProperties(hutool包)时，类2的pic直接转为JSON字符串，导致多出一组"[]"，每次操作都要多出一组"[]",点赞\取关次数多了，就会导致这个字符串非常长！！！于是我开启了第二次coding

第二次coding：了解了原因，我就看之前我写的代码。然后我就想，既然这样，每次点赞时，把pic这个属性解析成类1的就行了，每次点赞取消时，先从redis中取出数据，再去做类型转换。做着做着，头发开始掉了。之前的代码由于隔周了，之间也没有做笔记，导致我从redis取动态信息这个逻辑做的十分乱。从新审视代码，发现我往redis中存的是类2，取出时是按照类1，然后取出时每次都去做pic类型转换再传给前端- -感觉自己真的rz...后来解决方法简单，新增动态时，就把pic转好再存redis，修改动态时，先把pic转换成string格式，再存mysql，再转换成数组，再存redis，逻辑疏通后，一气呵成。

贴上部分数据转换的代码

新增动态：

```java
   dynamic.setCreateTime(new Date());
        dynamic.setLikes(0);
        dynamic.setComments(0);
        int insert = mapper.insert(dynamic);
        if (insert == 1) {
            //往数据库插入成功，开始类型转换插入redis
            DynamicDTO dynamicRedis = new DynamicDTO();
            BeanUtil.copyProperties(dynamic, dynamicRedis, true);
            String[] pics = StrUtil.removeAll(dynamic.getPic(), '[', ']').split(",");
            pics = pics.length==0?new String[]{}:  Arrays.stream(pics).map(p -> p.replace("\"", "")).toArray(String[]::new);
            dynamicRedis.setPic(pics);
            RedisData data = RedisData.getRedisData(String.class, RedisKind.STRING, JSONUtil.toJsonStr(dynamicRedis), "set", RedisConstant.DYNAMIC_KEY + dynamic.getId());
            SendData send = new SendData();
            send.setDataType(true);
            send.setRedisData(data);
            dataPublisher.redisData(JSONUtil.toJsonStr(send));
            //给所有粉丝推送动态id(异步多线程)
            executePublish(dynamic.getUserId(), dynamic);
        }
```

点赞/取赞时

```java
String json = redisTemplate.opsForValue().get(RedisConstant.DYNAMIC_KEY + dynamicId);
DynamicDTO dynamicDTO = JSONUtil.toBean(json, DynamicDTO.class);
//开始类型转换
StringBuffer pic=new StringBuffer("[");
String[] strings = dynamicDTO.getPic();
int length = strings.length;
for(int i = 0; i< length; i++){
    if(i!=length){
        pic.append(strings[i]+",");
    }else{
        pic.append(strings[i]);
    }
}
pic.append("]");
```

以后一个逻辑一定要及时做完，错过了按两种解法写，会都完不成- -

### 36、删除动态后，重新获取收件箱中的动态直接报错500

错误原因：删除动态后没有删除收件箱中的id，以及redis中存放发布文章的id，导致获取时得到一个null对象，再进行后续操作时会报空指针异常。

这个逻辑不应该再删除动态时做，不然用户多了一个一个用户遍历删除会导致服务器工作量太大。把更新动态的操作放到用户查询不到动态时，从收件箱中删除动态id。

### 37、给项目整合websocket实现聊天功能

功能板块：campus-message

由于websocket是ws请求 所以在这暂时没有通过网关来接收请求，后期在研究

项目结构：

![](images/websocket-structure.png)

导入依赖包：

```xml
        <!--websocket-->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-websocket</artifactId>
        </dependency>
```

配置类：

```java
/**
 * websocket的配置
 */
@Configuration
public class WebSocketConfig {

    
    /**
     * 服务器节点
     *
     * 如果使用独立的servlet容器，而不是直接使用springboot的内置容器，就不要注入ServerEndpointExporter，因为它将由容器自己提供和管理
     * @return
     */
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
```

处理消息类

```java
@Slf4j
@Component
@ServerEndpoint("/websocket/{userId}")
public class WebSocket {

    /**
     * 在线人数
     */
    public static int onlineNumber = 0;
    /**
     * 以用户的id为key，WebSocket为对象保存起来
     */
    private static Map<String, WebSocket> clients = new ConcurrentHashMap<String, WebSocket>();
    /**
     * 会话
     */
    private Session session;
    /**
     * 用户名称
     */
    private String UserId;

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * OnOpen 表示有浏览器链接过来的时候被调用
     * OnClose 表示浏览器发出关闭请求的时候被调用
     * OnMessage 表示浏览器发消息的时候被调用
     * OnError 表示有错误发生，比如网络断开了等等
     */

    /**
     * 建立连接
     *
     * @param session
     */
    @OnOpen
    public void onOpen(@PathParam("userId") String userId, Session session) {
        onlineNumber++;
        log.info("现在来连接的客户id：" + session.getId() + "用户id：" + userId);
        this.UserId = userId;
        this.session = session;
        log.info("有新连接加入！ 当前在线人数" + onlineNumber);
        try {
            Map<String, Object> map1 = new HashMap<>();
            //给所有在线好友推送上线信息
            sendMessageAll("好友上线了", userId, "1");
            //把自己的信息加入到map当中去
            clients.put(userId, this);
            //给自己发一条消息：告诉自己现在都有谁在线
            Map<String, Object> map2 = new HashMap<>();
            map2.put("messageType", 3);
            //移除掉自己
            Set<String> set = clients.keySet();
            map2.put("onlineUsers", set);
            sendMessageTo("在线用户: " + set.size() + "人", userId, "3");
        } catch (IOException e) {
            log.info(userId + "上线的时候通知所有人发生了错误");
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.info("服务端发生了错误" + error.getMessage());
        //error.printStackTrace();
    }

    /**
     * 连接关闭
     */
    @OnClose
    public void onClose() {
        onlineNumber--;
        //webSockets.remove(this);
        clients.remove(UserId);
        try {
            //messageType 1代表上线 2代表下线 3代表在线名单  4代表普通消息
            Map<String, Object> map1 = new HashMap<>();
            sendMessageAll("有好友下线了", UserId, "2");
        } catch (IOException e) {
            log.info(UserId + "下线的时候通知所有人发生了错误");
        }
        log.info("有连接关闭！ 当前在线人数" + onlineNumber);
    }

    /**
     * 收到客户端的消息
     *
     * @param message 消息
     * @param session 会话
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            log.info("来自客户端消息：" + message + "客户端的id是：" + session.getId());
            Map jsonObject = JSONUtil.toBean(message, Map.class);
            String textMessage = jsonObject.get("message").toString();
            String tousername = jsonObject.get("to").toString();
            sendMessageTo(textMessage, tousername, "4");
        } catch (Exception e) {
            log.info("发生了错误了");
        }
    }

    public void sendMessageTo(String message, String ToUserId, String type) throws IOException {
        Message m = new Message();
        m.setMessage(message);
        m.setFromId(this.UserId);
        m.setToId(ToUserId);
        m.setMessageType(type);
        for (WebSocket item : clients.values()) {
            if (item.UserId.equals(ToUserId)) {
                item.session.getAsyncRemote().sendText(JSONUtil.toJsonStr(m));
                m = null;
                break;
            }
        }
        if(m!=null){
            //存入redis中
        }
    }

    public void sendMessageAll(String message, String FromUserId, String type) throws IOException {
        //获取好友列表
        Set<String> members = redisTemplate.opsForSet().members(RedisConstant.USER_FRIEND + FromUserId);
        //两set取交集
        members.retainAll(clients.keySet());
        for (String member : members) {
            WebSocket webSocket = clients.get(member);
            Message m = new Message();
            m.setMessage(message);
            m.setFromId(FromUserId);
            m.setToId(webSocket.UserId);
            m.setMessageType(type);
            webSocket.session.getAsyncRemote().sendText(JSONUtil.toJsonStr(m));
        }
    }

    public static synchronized int getOnlineCount() {
        return onlineNumber;
    }

}
```



前端：

```js
/**
 * TODO websocket封装
 * 2020年3月19日14:30:03
 */
const config = require('./config.js')
const app = getApp();
const host = config.websocketServer; // websocket服务器baseUrl
let sotk = null;
let socketOpen = false;

function ws_connect(reMsg,id) {
	sotk = wx.connectSocket({
		url: host+id,
		header: {
			'content-type': 'application/json'
		}
	})
	sotk.onOpen(res => {
		socketOpen = true;
		console.log('监听 WebSocket 连接打开事件。', res);
	})
	sotk.onClose(onClose => {
		socketOpen = false;
		console.log('监听 WebSocket 连接关闭事件。', onClose)
	})
	sotk.onError(onError => {
		socketOpen = true;
		console.log('监听 WebSocket 错误。错误信息', onError)
	})
	// 收到消息
	sotk.onMessage(onMessage => {
		reMsg(onMessage.data);
	})
}

function sendMsg(msg, success) {
	if (socketOpen) {
		console.log('通过 WebSocket 连接发送数据', JSON.stringify(msg))
		sotk.send({
			data: JSON.stringify(msg)
		}, function (res) {
			success(res)
		})
	}
}

function getSotk(){
  if(socketOpen){
    return sotk;
  }else{
    return null;
  }
}

module.exports.ws_connect = ws_connect;
module.exports.sendMsg = sendMsg;
module.exports.getSotk= getSotk;
```



这样基本上已经整合好了，后端差的不多，仅仅剩余对不在线的用户的处理，以及获取历史消息接口的编写。前端还有很多逻辑要去梳理。

### 38、@ServerEndpoint整合redis失效

Spring管理采用单例模式（singleton），而 WebSocket 是多对象的，即每个客户端对应后台的一个 WebSocket 对象，也可以理解成 new 了一个 WebSocket，这样当然是不能获得自动注入的对象了，因为这两者刚好冲突。

@Autowired 注解注入对象操作是在启动时执行的，而不是在使用时，而 WebSocket 是只有连接使用时才实例化



```java
private static StringRedisTemplate  redisTemplate;
/**
 WebSocket为代码段所在的类的名字
 **/
@Autowired
private void setRedisTemplate(StringRedisTemplate  stringRedisTemplate){

    WebSocket.redisTemplate= stringRedisTemplate;

}
```

### 39、springcloud模块间的通信（整合feign）

1、添加注解

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

2、新建模块 campus-feign用于统一管理client

```java
package com.copyctrl.feignapi.client;

import com.copyctrl.campus.common.model.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @author:JH
 * @version:1.0
 */

@FeignClient("localhost:8088/portal/passage")
//等使用docker部署时才能指定服务名，现在只能用地址测试(服务名)
public interface PassageClient {
    @GetMapping("/kind")
    public ApiResponse getAllKinds();
    @GetMapping("/detail/{id}")
    public ApiResponse getById(@PathVariable Integer id);
}
```

3、在要使用的模块启动类添加注解(在此之前把campus-feign作为依赖导入模板)

```java
@EnableFeignClients(basePackages = "com.copyctrl.feignapi.client")
```

4、在使用的controller中自动注入客户端

```java
@Autowired
PassageClient client;
```

5、调用接口的方法使用（底层调用springmvc机制）

```java
@GetMapping("/kind/all")
public ApiResponse getAllKinds(){
    return client.getAllKinds();
}
```

### 40、启动报错: @RequestMapping annotation not allowed on @FeignClient interface

@RequestMapping和@FeignClient不能同时使用。

可以把请求前缀直接放在@FeignClient注解中

## 前端

### 1、使用vantweapp时，Sidebar 侧边导航没有独立的下拉框，需要和文章共享一个下拉框。

需要对页面进行分块。由于左右分块影响页面展示效果，所以还是使用了colorui的顶部导航栏取代原来的方案。

### 2、微信小程序设置全局字体样式

```css
page {
  font-family:"PingFangSC-Thin";
   font-size:35rpx;          /*微信小程序中，使用rpx做单位*/
   background-color:whitesmoke;
}
```

app.wxss

### 3、wxml使用wx:for不搭配wx:key控制台报错

wx:for定义：

官方文档：在组件上使用 `wx:for` 控制属性绑定一个数组，即可使用数组中各项的数据重复渲染该组件。

默认数组的当前项的下标变量名默认为 `index`，数组当前项的变量名默认为 `item`

wx:key定义：

官方文档：如果列表中项目的位置会动态改变或者有新的项目添加到列表中，并且希望列表中的项目保持自己的特征和状态（如 [input](https://developers.weixin.qq.com/miniprogram/dev/component/input.html) 中的输入内容，[switch](https://developers.weixin.qq.com/miniprogram/dev/component/switch.html) 的选中状态），需要使用 `wx:key` 来指定列表中项目的唯一的标识符。

### 4、var、let、const它们声明变量的区别

① var声明的变量属于函数作用域；let 和 const 声明的变量属于块级作用域，不能跨函数访问；

② var存在变量提升现象，而 let 和 const 没有；

③ var变量可以重复声明，值可改变；在同一个块级作用域下：let变量不能重新声明；const定义的变量是常量，声明时必须赋值，但不允许重复赋值，如果定义的是引用类型，可以修改数据内部结构。

### 5、js中==与===的区别

简单来说： == 代表相同， ===代表严格相同, 为啥这么说呢， 

这么理解： 当进行双等号比较时候： 先检查两个操作数数据类型，如果相同， 则进行===比较， 如果不同， 则愿意为你进行一次类型转换， 转换成相同类型后再进行比较， 而===比较时， 如果类型不同，直接就是false.

操作数1 == 操作数2， 操作数1 === 操作数2

比较过程：

　　双等号==： 

　　（1）如果两个值类型相同，再进行三个等号(===)的比较

　　（2）如果两个值类型不同，也有可能相等，需根据以下规则进行类型转换在比较：

　　　　1）如果一个是null，一个是undefined，那么相等

　　　　2）如果一个是字符串，一个是数值，把字符串转换成数值之后再进行比较

　　

　　三等号===:

　　（1）如果类型不同，就一定不相等

　　（2）如果两个都是数值，并且是同一个值，那么相等；如果其中至少一个是NaN，那么不相等。（判断一个值是否是NaN，只能使用isNaN( ) 来判断）

　　（3）如果两个都是字符串，每个位置的字符都一样，那么相等，否则不相等。

　　（4）如果两个值都是true，或是false，那么相等

　　（5）如果两个值都引用同一个对象或是函数，那么相等，否则不相等

　　（6）如果两个值都是null，或是undefined，那么相等

 

### 6、 wx.uploadFile遇到的坑

wx.uploadFile返回的是一整个字符串，不是json对象，在js里转成json才能继续使用



### 7、切换tarbar时，自动调用onReachBottom函数（下拉到底）

原因：在onshow里获取数据导致页面高度发生变化，把在onshow里的请求改到onload中即可。

在此项目中影响不大 部分页面也就没有改这个逻辑，但是是个坑可以记录一下。

### 8、this.setData修改数组内部元素的值

```js
  this.setData({

   ['dynamics['+index+']']:dynamic

  })
```

### 9、text文本复制

```html
<view class="padding-top">
    <text class="text-df padding" selectable> 账号：1556527833</text>
</view>
```

### 10、关于textarea中输入的数据配合bindblur js中获取不到输入内容的问题

微信小程序中textarea没有bindchange事件，所以无法在输入时给变量赋值。

虽然可以使用bindblur事件，但是绑定bindblur事件，如果再点击按钮，则先执行完按钮事件后，再去执行bindblur事件，所以在js文件取不到输入值，

**解决方法：**结合from表单，textarea文本框输入后，再去点击提交按钮，这时会先执行textarea事件（获取文本框输入内容），再去执行数据提交，这样问题就解决了

### 11、小程序编译出现编码问题

把js中的乱码删除，编码格式设置为utf8即可。

### 



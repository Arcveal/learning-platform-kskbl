package com.learning.config;

import com.learning.entity.Question;
import com.learning.entity.User;
import com.learning.repository.QuestionRepository;
import com.learning.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器
 * 应用启动时自动检查并创建测试账号和示例题目
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           QuestionRepository questionRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initUsers();
        initQuestions();
    }

    /** 初始化测试账号 */
    private void initUsers() {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setNickname("管理员");
            admin.setRole("STUDENT");
            userRepository.save(admin);

            User zhangsan = new User();
            zhangsan.setUsername("zhangsan");
            zhangsan.setPassword(passwordEncoder.encode("123456"));
            zhangsan.setNickname("张三");
            zhangsan.setRole("STUDENT");
            userRepository.save(zhangsan);

            System.out.println(">> 测试账号已创建: admin/123456, zhangsan/123456");
        }
    }

    /** 初始化示例题目 */
    private void initQuestions() {
        if (questionRepository.count() > 0) return;

        addQuestion("数学", "SINGLE", "设函数 f(x)=x²-2x+3，则 f(1) 的值为？",
                "[\"0\",\"1\",\"2\",\"3\"]", "C", "将 x=1 代入 f(x)=x²-2x+3，得 f(1)=1-2+3=2", "EASY", "函数,基础");

        addQuestion("数学", "SINGLE", "已知集合 A={1,2,3}，B={2,3,4}，则 A∩B 等于？",
                "[\"{1}\",\"{2,3}\",\"{1,4}\",\"{1,2,3,4}\"]", "B", "交集A∩B包含同时属于A和B的元素，即2和3", "EASY", "集合");

        addQuestion("数学", "MULTI", "下列哪些是偶函数？（多选）",
                "[\"f(x)=x²\",\"f(x)=cos(x)\",\"f(x)=x³\",\"f(x)=|x|\"]", "ABD", "偶函数满足f(-x)=f(x)。x²、cos(x)、|x|都是偶函数，x³是奇函数", "MEDIUM", "函数,奇偶性");

        addQuestion("语文", "SINGLE", "\"学而时习之，不亦说乎\"出自哪部经典？",
                "[\"《孟子》\",\"《论语》\",\"《大学》\",\"《中庸》\"]", "B", "这句话出自《论语·学而》，是孔子关于学习方法的著名论述", "EASY", "文言文,经典");

        addQuestion("语文", "FILL", "补全诗句：春风又绿江南岸，____。",
                null, "明月何时照我还", "出自王安石《泊船瓜洲》，表达了诗人对故乡的思念之情", "MEDIUM", "古诗,默写");

        addQuestion("英语", "SINGLE", "She ___ to school by bus every day.",
                "[\"go\",\"goes\",\"going\",\"gone\"]", "B", "主语She是第三人称单数，且有every day表示一般现在时，动词用goes", "EASY", "语法,时态");

        addQuestion("计算机", "SINGLE", "在Java中，下列哪个关键字用于实现接口？",
                "[\"extends\",\"implements\",\"abstract\",\"interface\"]", "B", "implements关键字用于类实现接口，extends用于继承类", "EASY", "Java,基础");

        addQuestion("计算机", "FILL", "HTTP协议默认使用端口号____，HTTPS默认使用端口号____。",
                null, "80,443", "HTTP使用80端口，HTTPS使用443端口进行加密通信", "EASY", "网络,基础");

        addQuestion("数学", "SUBJECTIVE", "请证明：对于任意正整数n，1²+2²+...+n² = n(n+1)(2n+1)/6",
                null,
                "可用数学归纳法证明：\n1. 当n=1时，左边=1，右边=1×2×3/6=1，成立\n2. 假设n=k时成立\n3. n=k+1时，左边=k(k+1)(2k+1)/6+(k+1)²=(k+1)(k+2)(2k+3)/6，成立\n得证",
                "第一步验证n=1成立；第二步假设n=k成立，推导n=k+1；用代数运算完成归纳步骤。",
                "HARD", "数学归纳法,证明");

        addQuestion("计算机", "SINGLE", "在关系型数据库中，以下哪个是SQL的聚合函数？",
                "[\"SELECT\",\"WHERE\",\"COUNT\",\"JOIN\"]", "C", "COUNT是聚合函数，用于统计行数。SUM、AVG、MAX、MIN等也是聚合函数", "MEDIUM", "数据库,SQL");

        System.out.println(">> 示例题目已初始化（10道）");
    }

    private void addQuestion(String subject, String type, String title,
                              String options, String answer, String analysis,
                              String difficulty, String tags) {
        Question q = new Question();
        q.setSubject(subject);
        q.setType(type);
        q.setTitle(title);
        q.setOptions(options);
        q.setAnswer(answer);
        q.setAnalysis(analysis);
        q.setDifficulty(difficulty);
        q.setTags(tags);
        questionRepository.save(q);
    }
}

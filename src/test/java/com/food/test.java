package com.food;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.food.domain.po.Order;
import com.food.domain.po.User;
import com.food.domain.vo.UserVO;
import com.food.mapper.OrderMapper;
import com.food.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.DateTimeLiteralExpression;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Slf4j
@SpringBootTest
public class test {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderMapper orderMapper;

    @Test
    public void QueryTest() {
        QueryWrapper<User> qw = new QueryWrapper();
        qw.eq("username", "abc");
        List<User> users = userMapper.selectList(qw);
        log.info(users.toString());
    }

    @Test
    public void LambdaTest() {
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        qw.eq(User::getUsername, "abc");
        List<User> users = userMapper.selectList(qw);
        log.info(users.toString());
    }

    @Test
    public void DateTest() {
        LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<>();
        LocalDate date = LocalDate.of(2008, 8, 8);
        //
//        qw.apply("date_format(create_time,'%Y-%m-%d') >= {0}", date);
//        qw.eq(Order::getStatus, "已下单");
        //
//        qw.ge(Order::getCreateTime, date);
//        qw.eq(Order::getStatus, "已下单");
        //
//        qw.and(wrapper -> wrapper
//                        .le(Order::getCreateTime, date)
//                        .eq(Order::getStatus, "已下单")
//                )
//                .or()
//                .eq(Order::getStatus, "已完成");
        //
        qw.select(Order::getOrderId,Order::getStatus).and(wrapper -> wrapper
                        .le(Order::getCreateTime, date)
                        .eq(Order::getStatus, "已下单")
                )
                .or()
                .eq(Order::getStatus, "已完成");
        List<Order> ordes = orderMapper.selectList(qw);
        ordes.forEach(order ->
                log.info("orderId={}, status={}", order.getOrderId(), order.getStatus())
        );
    }

    @Test
    public void PageTest() {
        Page<User> page = new Page<>(1, 2);
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        qw.eq(User::getStatus,1);

        IPage<User> iPage = userMapper.selectPage(page,qw);
//多表分页
//// 1. 在 UserMapper 中定义方法
//        IPage<User> selectUserPage(Page<User> page, @Param("ew") Wrapper<User> wrapper);
//
//// 2. 在 XML 中写自定义 SQL（不用加 LIMIT）
//<select id="selectUserPage" resultType="User">
//                SELECT u.*, d.dept_name
//        FROM user u
//        LEFT JOIN dept d ON u.dept_id = d.id
//        ${ew.customSqlSegment}  <!-- 自动拼接查询条件 -->
//                </select>
//
//// 3. 调用时和普通分页一样
//        Page<User> page = new Page<>(1, 2);
//        IPage<User> iPage = userMapper.selectUserPage(page, queryWrapper);

        System.out.println("总页数：" + iPage.getPages());  // 总页数
        System.out.println("总记录数：" + iPage.getTotal());  // 总记录数
        List<User> records = iPage.getRecords();  // 当前页数据
        records.forEach(System.out::println);

        //链式调用
        // 查询年龄>21且名字含“小”的用户
//        List<User> userList = userService
//                .lambdaQuery()                // 开启链式查询
//                .gt(User::getAge, 21)        // 条件1：年龄>21
//                .like(User::getName, "小")    // 条件2：名字含“小”
//                .list();                      // 执行查询，返回列表
//
//        // 打印结果
//        userList.forEach(System.out::println);
    }
}

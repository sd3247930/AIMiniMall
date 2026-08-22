package com.minimall.service;

import com.minimall.entity.User;
import com.minimall.util.MemberTier;
import org.springframework.stereotype.Service;

/**
 * 会员服务：等级计算、折扣、会员信息汇总（业务规则见 MemberTier）
 */
@Service
public class MemberService {

    /** 按累计消费刷新会员等级（支付成功后调用），返回新等级 */
    public int refreshLevel(User user) {
        int level = MemberTier.resolveLevel(user.getTotalSpent());
        user.setMemberLevel(level);
        return level;
    }
}

create table community_tag
(
    tid      bigint auto_increment comment '标签ID'
        primary key,
    tag_name varchar(20)   not null comment '标签内容',
    tag_uses int default 0 null comment '标签使用量'
)
    row_format = DYNAMIC;

create table community_tag_post_relations
(
    relation_id bigint auto_increment comment '关联id'
        primary key,
    tag_id      bigint  not null comment '标签id',
    post_id     bigint  not null comment '帖子id',
    type        tinyint null comment '文章类型',
    constraint tag_id
        unique (tag_id, post_id)
);

create table like_record
(
    id          bigint auto_increment comment '主键'
        primary key,
    user_id     bigint            null comment '用户id',
    post_id     bigint            null comment '帖子id',
    delete_flag tinyint default 0 null comment '删除标记'
);

create table message
(
    message_id   bigint auto_increment comment '消息ID'
        primary key,
    sender_id    bigint            not null comment '发送者用户ID',
    receiver_id  bigint            not null comment '接收者用户ID',
    post_id      bigint            not null comment '文章ID',
    message_type int               not null comment '消息类型ID',
    content      varchar(100)      null comment '消息内容',
    status       tinyint default 0 null comment '消息状态（已读1、未读0）',
    created_at   datetime          not null comment '消息发送时间'
)
    comment '消息表';

create table message_type
(
    type_id    bigint auto_increment comment '消息类型ID'
        primary key,
    type_name  varchar(255)                       not null comment '消息类型名称（点赞、评论,收藏等）',
    created_at datetime default CURRENT_TIMESTAMP not null comment '创建时间'
)
    comment '消息类型表';

create table message_user_notice
(
    id        bigint auto_increment comment '主键自增'
        primary key,
    user_id   bigint            null comment '用户id',
    notice_id bigint            null comment '公告id',
    status    tinyint default 0 null comment '消息状态（已读1、未读0）'
)
    comment '公告-用户表';

create table post
(
    id            bigint auto_increment comment '主键自增'
        primary key,
    user_id       bigint            null comment '发帖用户id',
    view_count    int     default 0 null comment '访问量',
    like_count    int     default 0 null,
    post_time     datetime          null comment '发布时间,格式为YYYY-MM-DD HH:MM:SS',
    title         varchar(30)       null comment '贴子标题(字符 <= 30)',
    post_txt      text              null comment '贴子文本内容(文本 <= 65535)',
    post_abstract varchar(100)      null comment '贴子摘要(字符 <= 100)',
    type          tinyint           null comment '类型(1博客|2公告|3交流 |4头脑风暴)',
    delete_flag   tinyint default 0 null comment '是否删除,0:未删除,1:已删除'
)
    comment '用户发的贴子内容';

create table post_comment_all
(
    id           bigint auto_increment comment '主键自增'
        primary key,
    comment_id   bigint            null comment '一级评论id',
    comment_user bigint            null comment '评论者(用户)id',
    point_user   bigint            null comment '该评论指向的用户id',
    comment_txt  varchar(300)      null comment '评论内容(文本 <= 300)',
    comment_time datetime          null comment '评论时间,格式为YYYY-MM-DD HH:MM:SS',
    like_count   bigint  default 0 null comment '点赞数量',
    delete_flag  tinyint default 0 null comment '是否删除,0:未删除,1:已删除'
)
    comment '无极评论';

create table post_comment_one
(
    id           bigint auto_increment comment '主键自增'
        primary key,
    post_id      bigint            null comment '被评论的贴子id',
    comment_user bigint            null comment '评论者(用户)id',
    comment_txt  varchar(300)      null comment '评论内容(文本 <= 300)',
    comment_time datetime          null comment '评论时间,格式为YYYY-MM-DD HH:MM:SS',
    like_count   bigint  default 0 null comment '点赞的数量',
    delete_flag  tinyint default 0 null comment '是否删除,0:未删除,1:已删除'
)
    comment '帖子一级评论';

create table post_comment_photo
(
    id          bigint auto_increment comment '主键自增'
        primary key,
    comment_id  bigint            null comment '评论id 一级评论 > 0，多级评论 < 0',
    photo_url   varchar(200)      null comment '图片url',
    delete_flag tinyint default 0 null comment '是否删除0否，1是'
)
    comment '评论的图片';

create table post_images
(
    id          bigint auto_increment comment '主键自增'
        primary key,
    post_id     bigint            null comment '贴子id',
    image_url   varchar(150)      null comment '图片url',
    delete_flag tinyint default 0 null comment '是否删除,0:未删除,1:已删除'
)
    comment '贴子的图片路径';

create table recruit_class
(
    id          bigint auto_increment comment 'ID，主键自增'
        primary key,
    grade       varchar(10)                          null comment '年级',
    clazz       varchar(15)                          null comment '班级',
    create_time datetime   default CURRENT_TIMESTAMP null comment '添加的时间',
    is_deleted  tinyint(1) default 0                 null comment '是否删除，0表示未删除，1表示已删除'
)
    comment '面试支持的班级' collate = utf8mb4_unicode_ci;

create table recruit_grade
(
    id          int auto_increment comment 'id'
        primary key,
    grade       varchar(255)                        not null comment '年级',
    create_time timestamp default CURRENT_TIMESTAMP null comment '时间，按照时间进行排序'
);

create table recruit_interview
(
    id               bigint auto_increment comment 'ID，主键自增'
        primary key,
    user_id          bigint       not null comment '面试人的ID，与面试人表关联',
    first_hr         bigint       not null comment '面试官1,和面试官的id关联',
    second_hr        bigint       not null comment '面试官2，和面试官的id关联',
    third_hr         bigint       not null comment '面试官3，和面试官的id关联',
    interview_time   varchar(50)  null comment '面试的时间',
    place            varchar(30)  null comment '面试的地点',
    first_comment    varchar(500) null comment '500字以内的面评(一面)',
    interview_status tinyint      null comment '面试的状态（2待面试3面试通过4待二面5淘汰6待反馈，和recruit_user表中的状态同步）',
    second_comment   varchar(500) null comment '500字以内的面评(二面)'
)
    comment '面试评价表' collate = utf8mb4_unicode_ci;

create table recruit_user
(
    id               bigint auto_increment comment '报名用户id，主键自增'
        primary key,
    name             varchar(10)                                null comment '姓名',
    grade            varchar(10)                                null comment '年级',
    clazz            varchar(15)                                null comment '班级',
    student_id       varchar(15)                                null comment '学号',
    sex              varchar(2)                                 null comment '性别',
    qq_number        varchar(15)                                null comment 'QQ',
    email            varchar(25)                                null comment '邮箱',
    file_url         varchar(500)                               not null comment '报名要的word文件的地址',
    create_time      datetime         default CURRENT_TIMESTAMP null comment '投递简历的时间',
    update_time      datetime         default CURRENT_TIMESTAMP null on update CURRENT_TIMESTAMP comment '上次状态修改的时间',
    is_deleted       tinyint unsigned default '0'               null comment '是否删除，0表示未删除，1表示已删除',
    interview_status tinyint unsigned default '0'               null comment '报名状态0待安排1报名失败2待面试3面试通过4待二面5淘汰6待反馈',
    first_hr         bigint                                     null comment '面试官1,和面试官的id关联',
    second_hr        bigint                                     null comment '面试官2,和面试官的id关联',
    third_hr         bigint                                     null comment '面试官3,和面试官的id关联',
    interview_time   datetime                                   null comment '面试时间',
    place            varchar(255)                               null comment '面试地点',
    first_comment    varchar(255)                               null comment '一面的面评',
    second_comment   varchar(255)                               null comment '二面的面评',
    constraint student_id
        unique (student_id)
)
    comment '报名的用户' collate = utf8mb4_unicode_ci;

create table user
(
    id                     bigint auto_increment comment '主键自增'
        primary key,
    ding_user_id           varchar(200)                       null comment '对应钉钉中的用户id',
    username               varchar(15)                        null comment '学号[账号]',
    email                  varchar(25)                        null comment '邮箱(<=25)',
    password               varchar(80)                        null comment '密码',
    name                   varchar(18)                        null comment '姓名 <= 5',
    sex                    varchar(2)                         null comment '性别',
    clazz                  varchar(15)                        null comment '班级<= 10',
    grade                  varchar(5)                         null comment '年级 <= 5',
    `group`                varchar(5)                         null comment '组别<= 5',
    direction              varchar(10)                        null comment '方向<= 10',
    study_id               varchar(15)                        null comment '学号<= 15',
    head_portrait          varchar(150)                       null comment '头像',
    phone                  varchar(11)                        null comment '手机号',
    qq                     varchar(15)                        null comment 'qq号',
    graduation_destination varchar(20) default '暂无'         null comment '毕业去向',
    user_destination       varchar(50) default '暂无个性签名' null comment '个性签名',
    life_photo             varchar(1000)                      null comment '生活照(文本为json格式的集合)',
    last_login_time        datetime                           null comment '最后登录时间,格式为YYYY-MM-DD HH:MM:SS',
    is_interview           tinyint     default 0              null comment '是否为面试官 1 为 是 | 0 为不是',
    delete_flag            tinyint     default 0              null comment '是否删除,0:未删除,1:已删除',
    constraint ding_user_id
        unique (ding_user_id),
    constraint email
        unique (email),
    constraint username
        unique (username)
)
    comment '用户表';

create table user_collect
(
    id           bigint auto_increment comment '主键自增'
        primary key,
    user_id      bigint            null comment '用户id',
    collect_post bigint            null comment '收藏的贴子id',
    collect_time datetime          null comment '收藏时间,格式为YYYY-MM-DD HH:MM:SS',
    delete_flag  tinyint default 0 null comment '是否删除,0:未删除,1:已删除'
)
    comment '用户的收藏[贴子]';

create table user_course
(
    id          bigint auto_increment comment '主键自增'
        primary key,
    use_id      bigint            null comment '用户id',
    monday      varchar(1000)     null comment '星期一的课表',
    tuesday     varchar(1000)     null comment '星期二的课表',
    wednesday   varchar(1000)     null comment '星期三的课表',
    thursday    varchar(1000)     null comment '星期四的课表',
    friday      varchar(1000)     null comment '星期五的课表',
    saturday    varchar(1000)     null comment '星期六的课表',
    sunday      varchar(1000)     null comment '星期日的课表',
    delete_flag tinyint default 0 null comment '是否删除,0:未删除,1:已删除'
)
    comment '用户的课程表';

create table user_permission
(
    id        bigint auto_increment comment '主键自增'
        primary key,
    user_id   bigint      null comment '用户id',
    authority varchar(15) null comment 'community:社区 |admin:概况+通讯录 |community_admin:社区管理 |recruit:招新管理 |admin_plus:权限管理'
)
    comment '角色表';



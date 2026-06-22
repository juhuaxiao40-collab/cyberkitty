package com.cyberkitty.dad

import kotlin.random.Random

class CatEventRepository {

    enum class CatEventType {
        MISS, PLAY, REST, WATER, SLEEP, LIFE
    }

    enum class CatReward {
        NONE, DRIED_FISH, HUG_BUFF, HEART
    }

    data class CatEvent(
        val id: String,
        val type: CatEventType,
        val notificationTitle: String,
        val notificationMessage: String,
        val arrivalSpeech: String,
        val reward: CatReward = CatReward.NONE,
        val rewardText: String? = null
    )

    private val events = listOf(
        CatEvent(
            id = "miss_today",
            type = CatEventType.MISS,
            notificationTitle = "小猫想爸爸啦",
            notificationMessage = "爸爸今天没有来看我呢～",
            arrivalSpeech = "爸爸回来啦！小猫刚刚一直在门口等你。",
            reward = CatReward.HUG_BUFF,
            rewardText = "小猫获得拥抱BUFF"
        ),
        CatEvent(
            id = "miss_quiet",
            type = CatEventType.MISS,
            notificationTitle = "房间有点安静",
            notificationMessage = "小猫在等爸爸回来。",
            arrivalSpeech = "这里刚刚好安静呀。爸爸回来以后，小猫就安心啦。",
            reward = CatReward.HUG_BUFF,
            rewardText = "小猫获得拥抱BUFF"
        ),
        CatEvent(
            id = "miss_dream",
            type = CatEventType.MISS,
            notificationTitle = "你在哪里呀",
            notificationMessage = "我刚刚梦到爸爸了。",
            arrivalSpeech = "梦里的爸爸摸了摸小猫，醒来以后还想再见一次。",
            reward = CatReward.HUG_BUFF,
            rewardText = "小猫获得拥抱BUFF"
        ),
        CatEvent(
            id = "play_yarn",
            type = CatEventType.PLAY,
            notificationTitle = "小猫发现毛线球",
            notificationMessage = "爸爸要不要陪我玩一下？",
            arrivalSpeech = "爸爸快看！毛线球滚到这里啦，要一起玩吗？"
        ),
        CatEvent(
            id = "play_fish",
            type = CatEventType.PLAY,
            notificationTitle = "发现一条小鱼干",
            notificationMessage = "快来看看！",
            arrivalSpeech = "爸爸快看！我找到小鱼干啦！",
            reward = CatReward.DRIED_FISH,
            rewardText = "获得小鱼干 x1"
        ),
        CatEvent(
            id = "play_share",
            type = CatEventType.PLAY,
            notificationTitle = "今天特别开心",
            notificationMessage = "想和爸爸分享～",
            arrivalSpeech = "今天的小猫心情亮晶晶的，第一时间就想告诉爸爸。"
        ),
        CatEvent(
            id = "rest_eyes",
            type = CatEventType.REST,
            notificationTitle = "爸爸眼睛累不累呀",
            notificationMessage = "陪小猫休息两分钟好不好？",
            arrivalSpeech = "我们一起眨眨眼、看看远一点的地方，小猫在这里陪你。",
            reward = CatReward.HEART,
            rewardText = "获得爱心 x1"
        ),
        CatEvent(
            id = "rest_sun",
            type = CatEventType.REST,
            notificationTitle = "小猫想晒太阳",
            notificationMessage = "爸爸陪我走两步吧～",
            arrivalSpeech = "走两步就好啦。小猫把暖暖的阳光分给爸爸一点。",
            reward = CatReward.HEART,
            rewardText = "获得爱心 x1"
        ),
        CatEvent(
            id = "rest_water",
            type = CatEventType.REST,
            notificationTitle = "一起去喝口水吧",
            notificationMessage = "小猫也渴啦。",
            arrivalSpeech = "咕噜咕噜。爸爸喝一口，小猫也喝一口。",
            reward = CatReward.HEART,
            rewardText = "获得爱心 x1"
        ),
        CatEvent(
            id = "water_time",
            type = CatEventType.WATER,
            notificationTitle = "小猫喝水时间到",
            notificationMessage = "爸爸也喝一口吧～",
            arrivalSpeech = "水杯是不是在旁边呀？小猫陪爸爸喝一口。",
            reward = CatReward.HEART,
            rewardText = "获得爱心 x1"
        ),
        CatEvent(
            id = "water_gulu",
            type = CatEventType.WATER,
            notificationTitle = "咕噜咕噜",
            notificationMessage = "小猫提醒喝水～",
            arrivalSpeech = "小猫刚喝完水，突然想到爸爸也可以喝一口。",
            reward = CatReward.HEART,
            rewardText = "获得爱心 x1"
        ),
        CatEvent(
            id = "water_cup",
            type = CatEventType.WATER,
            notificationTitle = "水杯是不是又被忘记啦？",
            notificationMessage = "小猫帮爸爸想起来了。",
            arrivalSpeech = "找到水杯了吗？找到的话，小猫今天就很有用啦。",
            reward = CatReward.HEART,
            rewardText = "获得爱心 x1"
        ),
        CatEvent(
            id = "sleep_tired",
            type = CatEventType.SLEEP,
            notificationTitle = "小猫困困了",
            notificationMessage = "爸爸早点休息吧～",
            arrivalSpeech = "小猫已经把被窝拍软啦，爸爸也早点睡好不好？"
        ),
        CatEvent(
            id = "sleep_save",
            type = CatEventType.SLEEP,
            notificationTitle = "今天先存档啦",
            notificationMessage = "明天继续陪爸爸。",
            arrivalSpeech = "今天的小猫日记写完啦。明天醒来还要第一个见爸爸。"
        ),
        CatEvent(
            id = "sleep_goodnight",
            type = CatEventType.SLEEP,
            notificationTitle = "晚安",
            notificationMessage = "小猫会守着房间睡觉。",
            arrivalSpeech = "晚安呀爸爸。小猫会乖乖守着这里。"
        ),
        CatEvent(
            id = "life_awake",
            type = CatEventType.LIFE,
            notificationTitle = "小猫刚刚睡醒",
            notificationMessage = "今天心情很好～",
            arrivalSpeech = "刚醒来的第一件事，就是想看看爸爸在不在。"
        ),
        CatEvent(
            id = "life_weather",
            type = CatEventType.LIFE,
            notificationTitle = "窗外天气不错",
            notificationMessage = "想和爸爸一起看看。",
            arrivalSpeech = "窗外亮亮的。小猫把这点好天气留给爸爸。"
        ),
        CatEvent(
            id = "life_heart",
            type = CatEventType.LIFE,
            notificationTitle = "今天发现了爱心",
            notificationMessage = "送给爸爸 ❤",
            arrivalSpeech = "这个爱心是小猫今天捡到的，送给爸爸。",
            reward = CatReward.HEART,
            rewardText = "获得爱心 x1"
        ),
        CatEvent(
            id = "life_yawn",
            type = CatEventType.LIFE,
            notificationTitle = "刚刚打了个哈欠",
            notificationMessage = "有点困困～",
            arrivalSpeech = "哈欠打到一半突然想起爸爸，小猫就精神一点点了。"
        ),
        CatEvent(
            id = "life_window",
            type = CatEventType.LIFE,
            notificationTitle = "小猫在窗边发呆",
            notificationMessage = "然后想起爸爸了。",
            arrivalSpeech = "发呆的时候，脑袋里慢慢冒出来的还是爸爸。"
        )
    )

    fun getEventById(id: String): CatEvent? = events.firstOrNull { it.id == id }

    fun getRandomEvent(type: CatEventType): CatEvent {
        val typedEvents = events.filter { it.type == type }
        return typedEvents[Random.nextInt(typedEvents.size)]
    }

    fun getRandomProactiveEvent(isMissingDaddy: Boolean, hourOfDay: Int): CatEvent {
        if (isMissingDaddy) return getRandomEvent(CatEventType.MISS)
        if (hourOfDay >= 22) return getRandomEvent(CatEventType.SLEEP)

        val pool = events.filter {
            it.type == CatEventType.PLAY ||
                it.type == CatEventType.LIFE ||
                it.type == CatEventType.WATER
        }
        return pool[Random.nextInt(pool.size)]
    }
}

package com.acglive.api.consumer;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import com.acglive.entity.query.StatisticInfoQuery;
import com.acglive.model.dto.user.UserChangeStatusRequest;
import com.acglive.model.dto.user.UserLoadRequest;
import com.acglive.model.dto.videoPost.VideoPostQueryRequest;
import com.acglive.model.entity.StatisticInfo;
import com.acglive.model.entity.User;
import com.acglive.model.entity.Video;
import com.acglive.model.entity.VideoFilePost;
import com.acglive.model.vo.VideoPostVO;

import java.util.List;
import java.util.Map;

/**
 * @author cgc
 * @date 2024/12/21
 * @description:
 */
@FeignClient(name = "acglive-web", contextId = "webClient")
public interface WebClient {

    @PostMapping("/inner/video/count")
    Long count(@RequestBody QueryWrapper<Video> videoQueryWrapper);

    @PostMapping("/inner/video/recommendVideo")
    Boolean recommendVideo(@RequestParam String videoId);

    @PostMapping("/inner/video/deleteVideo")
    void deleteVideo(@RequestParam String videoId, @RequestParam String userId);

    @PostMapping("/inner/videoPost/loadVideoPost")
    List<VideoPostVO> loadVideoPost(@RequestBody VideoPostQueryRequest videoPostQueryRequest);

    @PostMapping("/inner/videoFilePost/selectVideoFileList")
    List<VideoFilePost> selectVideoFileList(@RequestParam("videoId") String videoId);

    @PostMapping("/inner/videoPost/auditVideo")
    void auditVideo(@RequestParam String videoId, @RequestParam Integer status, @RequestParam String reason);

    @PostMapping("/inner/statistic/findListTotalInfo")
    List<StatisticInfo> findListTotalInfo(@RequestBody StatisticInfoQuery statisticInfoQuery);

    @PostMapping("/inner/statistic/getTotalStatistic")
    Map<String, Integer> getTotalStatistic(@RequestParam String userId);

    @PostMapping("/inner/statistic/list")
    List<StatisticInfo> list(@RequestParam Integer dateType);

    @PostMapping("/inner/statistic/findUserCountTotalInfo")
    List<StatisticInfo> findUserCountTotalInfo(@RequestBody StatisticInfoQuery query);

    @GetMapping("/inner/user/count")
    Integer count();

    @PostMapping("/inner/user/page")
    Page<User> page(@RequestBody UserLoadRequest userLoadRequest);

    @PostMapping("/inner/user/changeStatus")
    Boolean changeStatus(@RequestBody UserChangeStatusRequest userChangeStatusRequest);
}

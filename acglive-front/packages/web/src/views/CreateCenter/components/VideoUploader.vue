<template>
  <div v-show="!startUpload" class="uploader-start-panel">
    <VideoUploadStart @addFile="addFile"></VideoUploadStart>
  </div>
  <div v-if="startUpload">
    <div class="file-list" v-draggable="[fileList, { animation: 150, handle: '.video-p' }]">
      <div class="file-item" v-for="(item, index) in fileList" :key="index">
        <div class="video-p">
          <div class="iconfont icon-video"></div>
          <div class="video-p-info">P{{ index + 1 }}</div>
        </div>
        <div class="video-info">
          <div class="video-title">
            <div class="upload-info">
              <div class="title">
                <el-input v-show="item.edit" :id="'file-input' + item.uid" v-model="item.fileName" size="small"
                  @blur="endEdit(index)"></el-input>
                <div v-show="!item.edit" class="title-show" @click="editFileName(index)">
                  {{ item.fileName }}
                </div>
              </div>
              <div class="upload-status">
                <span v-if="item.status === 'uploading'">
                  已经上传：{{ Local.size2Str(item.uploadSize) }}/{{
                    Local.size2Str(item.totalSize)
                  }}
                </span>
                <span v-else :class="['iconfont', 'icon-' + STATUS[item.status as keyof Status].icon]"
                  :style="{ color: STATUS[item.status as keyof Status].color }">
                  {{ STATUS[item.status as keyof Status].desc }}</span>
              </div>
            </div>
            <div class="op">
              <div class="item percent" v-if="item.status === 'uploading'">
                {{ item.uploadPercent }}%
              </div>
              <template v-if="item.status === 'uploading'">
                <div v-if="item.pause" class="item iconfont icon-play3" @click="restartUpload(item.uid)"></div>
                <div v-else class="item iconfont icon-pause" @click="pauseUpload(item.uid)"></div>
              </template>
              <div class="item iconfont icon-del" @click="delFile(index)"></div>
            </div>
          </div>
          <div class="video-progress" v-if="item.status === 'uploading' || item.status === 'success'">
            <el-progress :percentage="item.uploadPercent" :show-text="false" :stroke-width="3"
              :status="item.status === 'uploading' ? '' : 'success'">
            </el-progress>
          </div>
        </div>
      </div>
    </div>
    <div class="add-video-btn" v-if="fileList.length < systemSettingStore.sysSetting.videoPCount">
      <el-upload multiple :show-file-list="false" :http-request="handleAddFile" :accept="proxy.videoAccept">
        <el-button type="primary">添加分P</el-button>
      </el-upload>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ElButton, ElInput, ElProgress, ElUpload } from 'element-plus';
import { useSystemSettingStore } from '@/stores/SystemSettingStore';
import VideoUploadStart from './VideoUploadStart.vue';
import { getCurrentInstance, nextTick, onUnmounted, ref, onMounted } from 'vue';
import { mitter } from '@/event/eventBus';
import { v4 as uuidv4 } from 'uuid'; // 引入 uuid 库
import { FileService } from '@/api/services/FileService';
import Local from '@/utils/Local';
import { vDraggable } from 'vue-draggable-plus'
import Message from "@/utils/Message";
import type { PostSignatureVO } from '@/api/models/response/CreateCenter/PostSignatureVO';
import { fi } from 'element-plus/es/locales.mjs';
import OSS from "ali-oss";
import { tokenToString } from 'typescript';
import { number } from 'echarts';

defineProps({
  videoList: {
    type: Array,
    default: [],
  },
})
const systemSettingStore = useSystemSettingStore();

// 定义 Status 接口
interface StatusItem {
  value: string;
  desc: string;
  color: string;
  icon: string;
}

interface Status {
  emptyFile: StatusItem;
  largeFile: StatusItem;
  waiting: StatusItem;
  uploading: StatusItem;
  fail: StatusItem;
  success: StatusItem;
}

const STATUS: Status = {
  emptyFile: {
    value: 'emptyFile',
    desc: '文件为空',
    color: '#F75000',
    icon: 'error',
  },
  largeFile: {
    value: 'largeFile',
    desc: '文件超过大小' + systemSettingStore.sysSetting.videoSize + 'MB',
    color: '#F75000',
    icon: 'error',
  },
  waiting: {
    value: 'waiting',
    desc: '等待上传',
    color: '#e6a23c',
    icon: 'waiting',
  },
  uploading: {
    value: 'uploading',
    desc: '上传中',
    color: '#409eff',
    icon: 'upload',
  },
  fail: {
    value: 'fail',
    desc: '上传失败',
    color: '#F75000',
    icon: 'error',
  },
  success: {
    value: 'success',
    desc: '上传完成',
    color: '#67c23a',
    icon: 'success',
  },
}

interface FileItem {
  file: File;
  uid: string;
  fileName: string;
  status: string;
  uploadSize: number;
  totalSize: number;
  uploadPercent: number;
  pause: boolean;
  chunkIndex: number;
  errorMsg: string | null;
  edit?: boolean;
  del?: boolean;
  uploadId?: string;
  fileId?: string;
  transferResult?: number;
  checkpoint?: Object
  ossUploadId?: string
  filePath?: string
}

// @ts-ignore
const { proxy } = getCurrentInstance()
//分片大小
const CHUNK_SIZE = proxy.chunkSize
//同时最大上传数量
const MAX_UPLOADING = proxy.maxUploading

const fileList = ref([] as any[])

let ossClient: any = null; // oss客户端实例
const checkpoints = {}; // 所有分片上传文件的检查点

const getFileByUid = (uid: string) => {
  return fileList.value.find((item) => {
    return item.uid == uid
  })
}

const startUpload = ref(false)
mitter.on('startUpload', () => {
  fileList.value = []
  startUpload.value = true
})

const addFile = (file: any) => {
  console.log("file", file)
  file = file.file;
  if (fileList.value.length >= systemSettingStore.sysSetting.videoPCount) {
    Message.warning('最多可以添加' + systemSettingStore.sysSetting.videoPCount + '个视频');
    return
  }
  console.log("file.file: ", file)
  let fileName = file.name
  console.log("fileName: ", fileName)
  const lastPoint = fileName.lastIndexOf('.')
  fileName = lastPoint == -1 ? fileName : fileName.substring(0, lastPoint)
  // 生成唯一的 UID
  const uid = uuidv4();
  const fileItem: FileItem = {
    file: file,
    //文件UID
    uid: uid,
    //文件名
    fileName: fileName,
    //上传状态
    status: STATUS.waiting.value,
    //已上传大小
    uploadSize: 0,
    //文件总大小
    totalSize: file.size,
    //上传进度
    uploadPercent: 0,
    //暂停
    pause: false,
    //当前分片
    chunkIndex: 0,
    //错误信息
    errorMsg: null,
    checkpoint: undefined,

    ossUploadId: undefined,
    filePath: undefined
  }
  //加入文件
  fileList.value.push(fileItem)
  if (fileItem.totalSize == 0) {
    fileItem.status = STATUS.emptyFile.value
    return
  }
  //判断文件大小
  if (fileItem.totalSize > systemSettingStore.sysSetting.videoSize * 1024 * 1024) {
    fileItem.status = STATUS.largeFile.value
    return
  }

  let uploadingFiles = fileList.value.filter((item) => {
    return item.status == STATUS.uploading.value
  })

  if (uploadingFiles.length >= MAX_UPLOADING) {
    return
  }
  uploadFile(fileItem.uid)
}

const handleAddFile = (options: any) => {
  addFile(options);
  return Promise.resolve(null);
};

const uploadFile = async (uid: string) => {
  const currentFile = getFileByUid(uid)
  if (!currentFile) {
    console.error(`File with UID ${uid} not found.`);
    return;
  }
  currentFile.status = STATUS.uploading.value

  //分片上传
  const file = currentFile.file
  const fileSize = currentFile.totalSize
  //小数部分取整
  const chunks = Math.ceil(fileSize / CHUNK_SIZE)
  let ossUploadId

  if (!currentFile.uploadId) {

    let resultData = await FileService.preUploadVideo(
      {
        fileName: currentFile.fileName,
        chunks,
      },
      (errorMsg) => {
        currentFile.status = STATUS.fail.value
        currentFile.errorMsg = errorMsg
      },
    )
    console.log("resultData: ", resultData)
    if (!resultData) {
      return
    }
    currentFile.filePath = resultData.filePath
    currentFile.uploadId = resultData.uploadId
    try {
      const res = await ossClient.multipartUpload(resultData.filePath, file, {
        progress: (p: number, checkpoint: Object) => {
          currentFile.uploadSize = Number(p * currentFile.totalSize)
          currentFile.uploadPercent = Number((p * 100).toFixed(2))
          currentFile.checkpoint = checkpoint
          if (checkpoint) {
            currentFile.ossUploadId = checkpoint.uploadId
          }
          console.log("res", checkpoint)
        },
        checkpoint: currentFile.checkpoint
      }
      );
      console.log("res", res)
      console.log("ossUploadId", currentFile.ossUploadId)

      currentFile.status = STATUS.success.value
    } catch (e) {
      // 捕获超时异常。
      if (e.code === 'ConnectionTimeoutError') {
        console.log('TimeoutError');
        // do ConnectionTimeoutError operation
        currentFile.status = STATUS.fail.value
      }
      console.log(e);
    }
  }

}
//暂停
const pauseUpload = (uid: string) => {
  const currentFile = getFileByUid(uid)
  currentFile.pause = true

  if (ossClient) ossClient.cancel();
}
//继续上传
const restartUpload = (uid: string) => {
  const currentFile = getFileByUid(uid)
  currentFile.pause = false
  uploadFile(uid)
}
//删除文件
const delFile = async (index: number) => {
  const currentFile = fileList.value[index]
  currentFile.del = true
  fileList.value.splice(index, 1)
  if (currentFile.fileId) {
    return
  }
  //如果是新上传的文件，删除直接删除服务器上的临时文件
  await FileService.delUploadVide(currentFile.filePath, currentFile.ossUploadId);
}

//编辑标题
const editFileName = (index: number) => {
  const currentFile = fileList.value[index]
  currentFile.edit = true
  nextTick(() => {
    const input = document.querySelector<HTMLInputElement>('#file-input' + currentFile.uid)
    setTimeout(() => {
      input?.focus()
    }, 100)
  })
}

const endEdit = (index: number) => {
  const currentFile = fileList.value[index]
  currentFile.edit = false
}

//获取文件列表
const getUploadFileList = () => {
  let failCount = 0
  let noUploadCount = 0

  for (
    let i = 0, item;
    (item = fileList.value[i]), i < fileList.value.length;
    i++
  ) {
    if (
      item.status === STATUS.fail.value ||
      item.status === STATUS.emptyFile.value
    ) {
      failCount++
      continue
    }

    if (
      item.status === STATUS.uploading.value ||
      item.status === STATUS.waiting.value
    ) {
      noUploadCount++
    }
  }

  if (failCount > 0) {
    Message.warning('请删除上传失败的文件')
    return null
  }
  if (noUploadCount > 0) {
    Message.warning('文件还未上传完成无法提交')
    return null
  }
  return fileList.value.map((item) => {
    return {
      uploadId: item.uploadId,
      fileId: item.fileId,
      fileName: item.fileName,
      filePath: item.filePath
    }
  })
}

const initUploader = (_startUpload: boolean, videoList: any[]) => {
  startUpload.value = _startUpload
  fileList.value.splice(0, fileList.value.length)
  videoList.forEach((item) => {
    if (item.transferResult === 1) {
      item.status = STATUS.success.value
    } else {
      item.status = STATUS.fail.value
    }
    item.uid = item.fileId
    item.uploadPercent = 100
    fileList.value.push(item)
  })

  FileService.getUploadPolicy().then(
    (token) => {
      console.log("token: ", token)
      ossClient = new OSS({
        // yourRegion填写Bucket所在地域。以华东1（杭州）为例，yourRegion填写为oss-cn-hangzhou
        region: token.region,
        // 填写步骤1.5生成的临时访问密钥AccessKey ID和AccessKey Secret，非阿里云账号AccessKey ID和AccessKey Secret
        accessKeyId: token.accessKeyId,
        accessKeySecret: token.accessKeySecret,
        // 填写步骤1.5生成的STS安全令牌（SecurityToken）
        stsToken: token.securityToken,
        authorizationV4: true,
        // 填写Bucket名称
        bucket: token.bucket,
      });
    }
  )
}




defineExpose({
  getUploadFileList,
  initUploader,
})

//重新加载
const reload = () => {
  for (let i = 0, item; (item = fileList.value[i]), i < fileList.value.length; i++) {

    const currentFile = fileList.value[i]
    if (currentFile.fileId) {
      continue
    }
    //如果是新上传的文件，删除直接删除服务器上的临时文件
    FileService.delUploadVide(currentFile.filePath, currentFile.ossUploadId);
  }
}
onMounted(() => {
  window.addEventListener('beforeunload', reload)
})
onUnmounted(() => {
  mitter.off('startUpload')
  window.removeEventListener('beforeunload', reload)
  reload()
})

</script>

<style scoped>
.file-list {
  background: #f6f7f8;
  border-radius: 5px;
  margin: 0 200px 0 20px;

  .file-item {
    padding: 10px;
    display: flex;
    margin-bottom: 10px;

    .video-p {
      flex-shrink: 0;
      position: relative;
      width: 44px;
      height: 40px;
      cursor: move;

      .icon-video {
        font-size: 40px;
        color: #a6def1;
        padding: 0;
      }

      .video-p-info {
        width: 35px;
        line-height: 40px;
        text-align: center;
        color: #fff;
        top: 0;
        left: 0;
        z-index: 1;
        position: absolute;
      }
    }

    .video-info {
      flex: 1;
      min-width: 0;
      padding-left: 10px;

      .video-title {
        display: flex;
        align-items: center;
        width: 100%;

        .upload-info {
          width: 100%;
          min-width: 0;
          flex: 1;

          .title {
            width: 100%;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;

            .title-show {
              line-height: 24px;
              padding-left: 7px;
              font-size: 12px;
            }
          }

          .upload-status {
            margin-top: 5px;
            color: #999;
            font-size: 12px;

            .iconfont {
              font-size: 12px;

              &::before {
                font-size: 16px;
                margin-right: 2px;
              }
            }
          }
        }

        .op {
          margin-left: 10px;
          display: flex;
          align-items: center;
          color: #909090;

          .item {
            margin-right: 10px;
            font-size: 13px;
          }

          .percent {
            width: 30px;
          }

          .iconfont {
            cursor: pointer;
            font-size: 20px;
            color: #909090;
          }
        }
      }

      .video-progress {
        margin-top: 5px;
      }
    }
  }
}

.add-video-btn {
  padding-left: 20px;
  margin-bottom: 10px;
}
</style>
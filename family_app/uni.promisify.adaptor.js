import { uni as uni2 } from '@dcloudio/uni-app'

function wrapper (originMethod) {
  return function (options = {}, ...args) {
    if (typeof options === 'string') {
      return originMethod({ url: options, ...args[0] || {} })
    }
    return new Promise((resolve, reject) => {
      originMethod({
        ...options,
        success: (res) => { resolve(res) },
        fail: (err) => { reject(err) }
      }, ...args)
    })
  }
}

const uniMethods = ['request', 'uploadFile', 'downloadFile', 'connectSocket', 'onSocketOpen', 'onSocketError', 'sendSocketMessage', 'onSocketMessage', 'closeSocket', 'onSocketClose', 'getStorage', 'setStorage', 'removeStorage', 'clearStorage', 'getStorageInfo', 'getLocation', 'chooseLocation', 'openLocation', 'getLocation', 'chooseImage', 'previewImage', 'compressImage', 'getImageInfo', 'saveImageToPhotosAlbum', 'chooseVideo', 'saveVideoToPhotosAlbum', 'getRecorderManager', 'getBackgroundAudioManager', 'createInnerAudioContext', 'createVideoContext', 'createLivePlayerContext', 'navigateTo', 'redirectTo', 'reLaunch', 'switchTab', 'navigateBack', 'showToast', 'showLoading', 'hideToast', 'hideLoading', 'showModal', 'showActionSheet', 'showLoading', 'login', 'checkSession', 'getUserInfo', 'authorize', 'openSetting', 'getSystemInfo', 'getNetworkType', 'startAccelerometer', 'stopAccelerometer', 'startCompass', 'stopCompass', 'makePhoneCall', 'scanCode', 'clipboardData', 'setClipboardData', 'screenShot', 'vibrateLong', 'vibrateShort', 'addPhoneContact', 'openBluetoothAdapter', 'closeBluetoothAdapter', 'getBluetoothAdapterState', 'startBluetoothDevicesDiscovery', 'stopBluetoothDevicesDiscovery', 'getBluetoothDevices', 'getConnectedBluetoothDevices', 'createBLEConnection', 'closeBLEConnection', 'getBLEDeviceServices', 'getBLEDeviceCharacteristics', 'readBLECharacteristicValue', 'writeBLECharacteristicValue', 'notifyBLECharacteristicValueChange', 'startBeaconDiscovery', 'stopBeaconDiscovery', 'getBeacons', 'setScreenBrightness', 'getScreenBrightness', 'setKeepScreenOn', 'getUserProfile', 'preLogin', 'getCode', 'phoneLogin']

uniMethods.forEach((name) => {
  if (!uni2[name]) return
  uni2[`_${name}`] = uni2[name]
  uni2[name] = wrapper(uni2[name])
})

export default uni2

import Foundation
import CoreMotion
import Combine

class DistanceMonitorService {
    private let motionManager = CMMotionManager()
    private let _distance = CurrentValueSubject<Float?, Never>(nil)
    private let _isTooClose = CurrentValueSubject<Bool, Never>(false)
    
    var distance: AnyPublisher<Float?, Never> { _distance.eraseToAnyPublisher() }
    var isTooClose: AnyPublisher<Bool, Never> { _isTooClose.eraseToAnyPublisher() }
    
    private var warningDistance: Float = 30.0 // 默认30厘米
    
    init() {
        setupMotionManager()
    }
    
    private func setupMotionManager() {
        motionManager.accelerometerUpdateInterval = 0.1
    }
    
    func startMonitoring() {
        guard motionManager.isAccelerometerAvailable else { return }
        
        motionManager.startAccelerometerUpdates(to: .main) { [weak self] data, error in
            guard let data = data else { return }
            
            // 计算加速度大小
            let x = data.acceleration.x
            let y = data.acceleration.y
            let z = data.acceleration.z
            let acceleration = sqrt(x * x + y * y + z * z)
            
            // 估算距离（这是一个简化的模型，实际应用中可能需要更复杂的算法）
            let estimatedDistance = 100.0 / (acceleration + 0.1)
            
            self?._distance.send(Float(estimatedDistance))
            self?._isTooClose.send(estimatedDistance < Double(self?.warningDistance ?? 30.0))
        }
    }
    
    func stopMonitoring() {
        motionManager.stopAccelerometerUpdates()
    }
    
    func setWarningDistance(_ distance: Float) {
        warningDistance = distance
    }
    
    static func setWarningDistance(_ distance: Int) {
        // 静态方法实现
    }
    
    static func setDistanceWarningEnabled(_ enabled: Bool) {
        // 静态方法实现
    }
} 
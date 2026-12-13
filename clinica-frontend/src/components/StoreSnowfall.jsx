import '../css/store-festive.css'

const flakes = Array.from({length: 22}, (_, index) => ({
    left: `${(index * 37 + 3) % 100}%`,
    size: [4, 6, 3, 5, 4, 7][index % 6],
    duration: 17 + (index % 6) * 2,
    delay: -(index * 1.7),
    drift: index % 2 === 0 ? '22px' : '-24px',
    opacity: index % 3 === 0 ? 0.62 : 0.82,
}))

function StoreSnowfall() {
    return (
        <div className="store-festive-snow" aria-hidden="true">
            {flakes.map((flake, index) => (
                <span
                    className={index % 4 === 1 ? 'store-festive-snow__crystal' : ''}
                    key={index}
                    style={{
                        '--snow-left': flake.left,
                        '--snow-size': `${flake.size}px`,
                        '--snow-duration': `${flake.duration}s`,
                        '--snow-delay': `${flake.delay}s`,
                        '--snow-drift': flake.drift,
                        '--snow-opacity': flake.opacity,
                    }}
                />
            ))}
        </div>
    )
}

export default StoreSnowfall

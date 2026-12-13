import '../css/christmas-garland.css'

function ChristmasGarland({className = ''}) {
    return (
        <svg
            className={`store-christmas-garland ${className}`}
            viewBox="0 0 1200 100"
            preserveAspectRatio="none"
            aria-hidden="true"
            focusable="false"
        >
            <path
                d="M0 10 C100 76 300 76 400 10 S700 76 800 10 S1100 76 1200 10"
                fill="none"
                stroke="#c9a45b"
                strokeWidth="2"
            />
            {[110, 260, 410, 560, 710, 860, 1010, 1150].map((x, index) => (
                <g
                    key={x}
                    transform={`translate(${x} ${index % 2 === 0 ? 34 : 54}) rotate(${index % 2 === 0 ? -5 : 5})`}
                    fill="none"
                    stroke="#2f7450"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth="4"
                >
                    <path d="M-44 0 Q0 9 44 0"/>
                    <path d="M-30 4l-15-12 M-30 4l-17 7 M-18 6l-12-15 M-18 6l-9 15 M-3 8l-5-18 M-3 8l3 18 M12 6l7-16 M12 6l14 14 M27 3l15-9 M27 3l17 8"/>
                </g>
            ))}
            <g stroke="#c9a45b" strokeWidth="2">
                <path d="M230 42v17 M600 48v21 M970 42v17"/>
            </g>
            <g>
                <circle cx="230" cy="68" r="10" fill="#a93646"/>
                <circle cx="227" cy="65" r="2.5" fill="#f3c5a6" opacity=".8"/>
                <circle cx="600" cy="83" r="12" fill="#d6b765"/>
                <circle cx="596" cy="79" r="3" fill="#fff1c8" opacity=".8"/>
                <circle cx="970" cy="68" r="10" fill="#a93646"/>
                <circle cx="967" cy="65" r="2.5" fill="#f3c5a6" opacity=".8"/>
            </g>
        </svg>
    )
}

export default ChristmasGarland

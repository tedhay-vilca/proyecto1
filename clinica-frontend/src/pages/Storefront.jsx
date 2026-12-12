import '../css/storefront-frame.css'
import {API_URL} from '../api'

function Storefront() {
    return (
        <main className="storefront-page">
            <iframe
                className="storefront-frame"
                src={`/storefront.html?api=${encodeURIComponent(API_URL)}`}
                title="Tóxica como tú, tienda de ropa materna"
            />
        </main>
    )
}

export default Storefront

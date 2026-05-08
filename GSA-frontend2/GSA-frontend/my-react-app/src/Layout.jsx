import { Route, Routes } from "react-router-dom"
import RealEstateOptimization from "./page/UploadPage"
import App from "./App"
import MatchingResult from "./page/Result"
const Layout = () =>{
return (
    <>
    <Routes>
        <Route path="/" element={<App/>}>
            <Route
            index
            element={
              <>
                <RealEstateOptimization/>
              </>
            }
          />
          <Route
            path="/result"
            element={
              <>
                <MatchingResult/>
              </>
            }
          />
        </Route>
    </Routes>
    </>
)

}
export default Layout;